package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.CloudBackupSnapshot
import com.example.data.CloudSyncAndKhatmahRepository
import com.example.data.GroupKhatmahRoom
import com.example.data.ParsedJuzAssignment
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.ui.components.UnifiedScreenHeader
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentLight
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudSyncKhatmahScreen(
    settings: AppSettings,
    onDataRestored: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabic = settings.language == AppLanguage.ARABIC
    val isDark = settings.isDarkTheme
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    fun launchGoogleSignIn() {
        val clientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            authError = if (isArabic) "إعدادات تسجيل الدخول بجوجل غير مكتملة" else "Google Sign-In configuration missing"
            return
        }
        val activity = context as? Activity
        if (activity == null) {
            authError = if (isArabic) "تعذر فتح نافذة تسجيل الدخول" else "Unable to launch sign-in dialog"
            return
        }
        isSigningIn = true
        authError = null
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
        scope.launch {
            try {
                val cred = credentialManager.getCredential(activity, request).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                    currentUser = Firebase.auth.currentUser
                    isSigningIn = false
                } else {
                    isSigningIn = false
                    authError = if (isArabic) "نوع بيانات الاعتماد غير متوقع" else "Unexpected credential type"
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
                isSigningIn = false
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed", e)
                isSigningIn = false
                authError = e.localizedMessage ?: if (isArabic) "تعذر تسجيل الدخول بجوجل" else "Google Sign-In failed"
            }
        }
    }

    fun performSignOut() {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Failed to clear credential state: ${e.message}")
                } finally {
                    Firebase.auth.signOut()
                    currentUser = null
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        UnifiedScreenHeader(
            title = if (isArabic) "السحابة والختمة الجماعية" else "Cloud Sync & Group Khatmah",
            subtitle = currentUser?.email ?: if (isArabic) "مزامنة حسابك مع الأهل والأصدقاء" else "Sync data & family Khatmah",
            isArabic = isArabic,
            isDark = isDark,
            leadingIcon = Icons.Default.CloudSync,
            onBack = onBack,
            backTestTag = "cloud_sync_back_button",
            trailingContent = {
                if (currentUser != null) {
                    IconButton(
                        onClick = { performSignOut() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("cloud_sign_out_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = if (isArabic) "تسجيل الخروج" else "Sign Out",
                            tint = GoldAccent
                        )
                    }
                }
            }
        )

        val user = currentUser
        if (user == null) {
            // Mandatory Interactive Google Sign-In Gate
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isArabic) "سجّل الدخول بحساب Google" else "Sign in with Google",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isArabic) {
                                "• حفظ تلقائي للختمة، العلامات المرجعية، التسبيح، الصيام، ومحاسبة النفس.\n• إنشاء ختمة جماعية مع العائلة والأصدقاء وتوزيع الـ 30 جزءاً لحظياً."
                            } else {
                                "• Sync Khatmah, Bookmarks, Tasbih, Fasting & Worship logs safely across devices.\n• Create live 30-Juz Group Khatmahs with family and friends."
                            },
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (authError != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = authError ?: "",
                                color = Color(0xFFDC2626),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { launchGoogleSignIn() },
                            enabled = !isSigningIn,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = if (isArabic) "تسجيل الدخول عبر Google" else "Continue with Google",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.5.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            key(user.uid) {
                AuthenticatedCloudAndKhatmahContent(
                    uid = user.uid,
                    displayName = user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore("@") ?: "مسلم",
                    email = user.email ?: "",
                    isArabic = isArabic,
                    isDark = isDark,
                    onDataRestored = onDataRestored
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedCloudAndKhatmahContent(
    uid: String,
    displayName: String,
    email: String,
    isArabic: Boolean,
    isDark: Boolean,
    onDataRestored: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { CloudSyncAndKhatmahRepository(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Cloud Sync, 1 = Group Khatmah
    var latestBackup by remember { mutableStateOf<CloudBackupSnapshot?>(null) }
    var isBusyBackup by remember { mutableStateOf(false) }

    var rooms by remember { mutableStateOf<List<GroupKhatmahRoom>>(emptyList()) }
    var roomsError by remember { mutableStateOf<String?>(null) }
    var newRoomTitle by remember { mutableStateOf("") }
    var joinCodeInput by remember { mutableStateOf("") }
    var isRoomBusy by remember { mutableStateOf(false) }
    var activeRoomId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uid) {
        repo.getLatestCloudBackup().onSuccess { latestBackup = it }
    }

    LaunchedEffect(uid) {
        repo.observeMyGroupKhatmahs(uid)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                roomsError = (firestoreError ?: error).localizedMessage
            }
            .collect { list ->
                rooms = list
                roomsError = null
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 2-Tab Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = { selectedTab = 0 },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedTab == 0) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (selectedTab == 0) GoldAccent else Color.Transparent),
                modifier = Modifier
                    .weight(1f)
                    .testTag("cloud_tab_sync")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "المزامنة السحابية" else "Cloud Sync",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (selectedTab == 0) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                onClick = { selectedTab = 1 },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedTab == 1) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (selectedTab == 1) GoldAccent else Color.Transparent),
                modifier = Modifier
                    .weight(1f)
                    .testTag("cloud_tab_group_khatmah")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Group, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "الختمة الجماعية" else "Group Khatmah",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (selectedTab == 1) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(EmeraldPrimaryDark, EmeraldPrimary)))
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(GoldAccent.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = GoldAccentLight, modifier = Modifier.size(28.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = displayName, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                    Text(text = email, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isArabic) "حالة النسخة السحابية" else "Cloud Backup Status",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val backup = latestBackup
                            if (backup != null) {
                                val dateStr = backup.updatedAt?.toDate()?.let {
                                    SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(it)
                                } ?: ""
                                Text(
                                    text = backup.summary,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 19.sp
                                )
                                if (dateStr.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isArabic) "آخر رفع: $dateStr • ${backup.deviceName}" else "Last sync: $dateStr • ${backup.deviceName}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GoldAccentLight else EmeraldPrimary
                                    )
                                }
                            } else {
                                Text(
                                    text = if (isArabic) "لا توجد نسخة سحابية مرفوعة بعد. اضغط «رفع الآن» لحفظ جميع بياناتك بأمان." else "No cloud backup yet. Tap Upload Now to sync.",
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    isBusyBackup = true
                                    scope.launch {
                                        val res = repo.uploadFullBackup(context, isArabic)
                                        isBusyBackup = false
                                        res.onSuccess {
                                            latestBackup = it
                                            Toast.makeText(
                                                context,
                                                if (isArabic) "تم رفع جميع بياناتك إلى السحابة بنجاح ✓" else "Synced to cloud successfully ✓",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }.onFailure { err ->
                                            Toast.makeText(context, err.localizedMessage ?: "Sync error", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                enabled = !isBusyBackup,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("cloud_upload_backup_btn")
                            ) {
                                if (isBusyBackup) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(19.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "رفع نسخة سحابية الآن" else "Upload Cloud Backup Now",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = {
                                    isBusyBackup = true
                                    scope.launch {
                                        val res = repo.restoreLatestBackup(context)
                                        isBusyBackup = false
                                        res.onSuccess { ok ->
                                            if (ok) {
                                                onDataRestored()
                                                Toast.makeText(
                                                    context,
                                                    if (isArabic) "تمت استعادة بياناتك من السحابة بنجاح ✓" else "Restored from cloud ✓",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    if (isArabic) "لم يتم العثور على نسخة سحابية لاستعادتها" else "No cloud backup found",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }.onFailure { err ->
                                            Toast.makeText(context, err.localizedMessage ?: "Restore error", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                enabled = !isBusyBackup && latestBackup != null,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("cloud_restore_backup_btn")
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(19.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "استعادة بياناتي من السحابة" else "Restore My Cloud Data",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Group Khatmah Tab
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Create or Join Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isArabic) "إنشاء ختمة جماعية جديدة (30 جزءاً)" else "Create New 30-Juz Group Khatmah",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = newRoomTitle,
                                    onValueChange = { newRoomTitle = it },
                                    placeholder = { Text(if (isArabic) "مثال: ختمة العائلة في رمضان" else "e.g. Family Ramadan Khatmah", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (newRoomTitle.isBlank() || isRoomBusy) return@Button
                                        isRoomBusy = true
                                        scope.launch {
                                            val res = repo.createGroupKhatmah(newRoomTitle, displayName)
                                            isRoomBusy = false
                                            res.onSuccess { created ->
                                                newRoomTitle = ""
                                                activeRoomId = created.id
                                                Toast.makeText(
                                                    context,
                                                    if (isArabic) "تم إنشاء الختمة! الكود: ${created.joinCode}" else "Created! Code: ${created.joinCode}",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }.onFailure { err ->
                                                Toast.makeText(context, err.localizedMessage ?: "Error", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = !isRoomBusy && newRoomTitle.isNotBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("group_khatmah_create_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = joinCodeInput,
                                    onValueChange = { joinCodeInput = it.uppercase().take(12) },
                                    placeholder = { Text(if (isArabic) "أدخل كود الانضمام (مثال: ABC123)" else "Enter Join Code", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (joinCodeInput.isBlank() || isRoomBusy) return@OutlinedButton
                                        isRoomBusy = true
                                        scope.launch {
                                            val res = repo.joinGroupKhatmahByCode(joinCodeInput)
                                            isRoomBusy = false
                                            res.onSuccess { joined ->
                                                if (joined != null) {
                                                    joinCodeInput = ""
                                                    activeRoomId = joined.id
                                                    Toast.makeText(context, if (isArabic) "تم الانضمام للختمة بنجاح ✓" else "Joined Khatmah ✓", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, if (isArabic) "لم يتم العثور على ختمة بهذا الكود" else "Khatmah code not found", Toast.LENGTH_SHORT).show()
                                                }
                                            }.onFailure { err ->
                                                Toast.makeText(context, err.localizedMessage ?: "Error", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = !isRoomBusy && joinCodeInput.length >= 4,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("group_khatmah_join_btn")
                                ) {
                                    Text(if (isArabic) "انضمام" else "Join", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (roomsError != null) {
                    item {
                        Text(text = roomsError ?: "", color = Color(0xFFDC2626), fontSize = 12.sp)
                    }
                }

                items(rooms, key = { it.id }) { room ->
                    val expanded = activeRoomId == room.id || rooms.size == 1
                    val progress = (room.completedCount.toFloat() / 30f).coerceIn(0f, 1f)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeRoomId = if (activeRoomId == room.id) null else room.id },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = room.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    Text(
                                        text = if (isArabic) {
                                            "الكود: ${room.joinCode} • المشاركون: ${room.memberUids.size} • المنجز: ${room.completedCount}/30"
                                        } else {
                                            "Code: ${room.joinCode} • Members: ${room.memberUids.size} • Done: ${room.completedCount}/30"
                                        },
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            val shareText = "📖 شارك معنا في «${room.title}» عبر تطبيق عُمر!\n🔑 كود الانضمام للختمة الجماعية: ${room.joinCode}"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "مشاركة كود الختمة"))
                                        }
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share Code", tint = GoldAccent)
                                    }
                                    if (room.creatorUid == uid) {
                                        IconButton(
                                            onClick = {
                                                scope.launch { repo.deleteGroupKhatmah(room.id) }
                                            }
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFDC2626))
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (room.completedCount == 30) Color(0xFF10B981) else GoldAccent,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            if (expanded) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isArabic) "اضغط على أي جزء متاح لحجزه، واضغط مجدداً عند إتمام قراءته ✓" else "Tap any open Juz to claim, tap again when done ✓",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // 30-Juz Grid (5 rows x 6 columns)
                                for (rowIdx in 0 until 5) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        for (colIdx in 0 until 6) {
                                            val juz = rowIdx * 6 + colIdx + 1
                                            val assignment = ParsedJuzAssignment.parse(room.juzAssignments[juz.toString()])
                                            val isMine = assignment?.uid == uid
                                            val isDone = assignment?.isDone == true

                                            val chipBg = when {
                                                isDone -> Color(0xFF10B981)
                                                isMine -> GoldAccent
                                                assignment != null -> MaterialTheme.colorScheme.surfaceVariant
                                                else -> EmeraldPrimary.copy(alpha = 0.14f)
                                            }
                                            val chipText = when {
                                                isDone -> Color.White
                                                isMine -> Color(0xFF0A1914)
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }

                                            Surface(
                                                onClick = {
                                                    scope.launch {
                                                        val res = repo.toggleJuzStatus(room, juz, displayName)
                                                        res.onFailure { err ->
                                                            Toast.makeText(context, err.localizedMessage ?: "", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(9.dp),
                                                color = chipBg,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(2.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = if (isDone) "$juz ✓" else "$juz",
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 12.sp,
                                                        color = chipText
                                                    )
                                                    if (assignment != null) {
                                                        Text(
                                                            text = assignment.displayName.take(6),
                                                            fontSize = 8.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            color = chipText.copy(alpha = 0.85f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
