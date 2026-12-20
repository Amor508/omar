import os, subprocess, re, json

audio_files = {
    "ATHAN_MAKKAH": ("adhan_makkah.mp3", 12),
    "ATHAN_MADINAH": ("adhan_madinah.mp3", 12),
    "ATHAN_AQSA": ("adhan_alaqsa.mp3", 12),
    "ATHAN_EGYPT": ("adhan_egypt.mp3", 12),
    "ATHAN_AFASY": ("adhan_afasy.mp3", 12),
    "ATHAN_ABDULBASIT": ("adhan_abdulbasit.mp3", 12),
    "ATHAN_MANSHI": ("adhan_minshawi.mp3", 12),
    "ATHAN_BOKHARI": ("adhan_bokhari.mp3", 12),
    "ATHAN_DOSARI": ("adhan_dosari.mp3", 12),
    "ATHAN_QATAMI": ("adhan_qatami.mp3", 12),
    "ATHAN_TURKI": ("adhan_turki.mp3", 12),
    "ATHAN_FAJR": ("adhan_fajr.mp3", 14),
    "IQAMA_FULL": ("iqama_makkah_basnawi.mp3", 6),
    "IQAMA_MAKKAH_ABBAS": ("iqama_makkah_abbas.mp3", 6),
    "IQAMA_SHORT_TAKBEER": ("iqama_short_takbeer.mp3", 4),
}

def get_duration(path):
    cmd = ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "default=noprint_wrappers=1:nokey=1", path]
    res = subprocess.run(cmd, stdout=subprocess.PIPE, text=True)
    return float(res.stdout.strip())

def get_speech_segments(path, expected_count):
    dur = get_duration(path)
    # try various noise thresholds to find pauses separating expected_count phrases
    best_cuts = None
    best_diff = 999
    
    for db in [-24, -26, -28, -30, -32, -35]:
        for d in [0.6, 0.8, 1.0, 1.2]:
            cmd = ["ffmpeg", "-i", path, "-af", f"silencedetect=noise={db}dB:d={d}", "-f", "null", "-"]
            res = subprocess.run(cmd, stderr=subprocess.PIPE, text=True)
            starts = [float(x) for x in re.findall(r"silence_start: ([\d\.]+)", res.stderr)]
            ends = [float(x) for x in re.findall(r"silence_end: ([\d\.]+)", res.stderr)]
            cuts = []
            for s, e in zip(starts, ends):
                cuts.append((s + e) / 2.0)
            cuts = [c for c in cuts if 2.0 < c < dur - 2.0]
            # filter cuts that are too close (< 4s apart)
            filtered = []
            for c in cuts:
                if not filtered or c - filtered[-1] > 4.5:
                    filtered.append(c)
            diff = abs(len(filtered) - (expected_count - 1))
            if diff < best_diff:
                best_diff = diff
                best_cuts = filtered
                if diff == 0:
                    break
        if best_diff == 0:
            break
            
    # If not exactly expected_count-1 cuts, interpolate or adjust
    if not best_cuts or len(best_cuts) != expected_count - 1:
        # construct proportional cuts
        step = dur / expected_count
        best_cuts = [step * (i + 1) for i in range(expected_count - 1)]
    
    # build intervals
    points = [0.0] + best_cuts + [dur]
    fractions = []
    for i in range(len(points) - 1):
        s_f = round(points[i] / dur, 3)
        e_f = round(points[i+1] / dur, 3)
        if i == len(points) - 2:
            e_f = 1.0
        fractions.append((s_f, e_f))
    return dur, fractions

results = {}
for key, (fname, cnt) in audio_files.items():
    p = os.path.join("app/src/main/res/raw", fname)
    if os.path.exists(p):
        dur, fracs = get_speech_segments(p, cnt)
        results[key] = {
            "file": fname,
            "duration": dur,
            "fractions": fracs
        }

with open("timing_results.json", "w") as out:
    json.dump(results, out, indent=2)

print("SUCCESS: Processed", len(results), "muezzins")
