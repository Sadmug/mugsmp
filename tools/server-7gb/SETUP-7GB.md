# MugSMP Season 3: 7 GB Dedicated RAM Server Guide

Running 375+ NeoForge 1.21.1 mods on ~7 GB dedicated RAM is doable if you keep the OS footprint tiny, cap off-heap memory, trim chunk/simulation distances, and use `zram` as a fast compressed safety net.

## 1. Lightweight OS (120-200 MB RAM)
- **Best choice:** **Debian 12/13 Minimal (headless, no desktop environment)** or **Alpine Linux** (note: on Alpine, use a glibc-compatible JDK or Debian chroot/container if any native library like SQLite/JNA complains; Debian Minimal headless uses only ~150 MB RAM and avoids musl/glibc issues with `sqlite-jdbc` and `voicechat`).
- Disable unnecessary services (`bluetooth`, `cups`, `avahi`, GUI/display manager).

## 2. Enable 4 GB zram Swap (Essential OOM Safety Net)
On Debian:
```bash
sudo apt update && sudo apt install -y zram-tools
```
Edit `/etc/default/zramswap`:
```ini
ALGO=zstd
PERCENT=60
PRIORITY=100
```
Apply:
```bash
sudo systemctl restart zramswap
sudo sysctl -w vm.swappiness=60
echo "vm.swappiness=60" | sudo tee /etc/sysctl.d/99-mugsmp.conf
```
This compresses cold Java/OS pages ~3:1 in RAM before ever touching disk, preventing OOM kills during chunk bursts.

## 3. Install Java 25 (Eclipse Temurin)
Java 25 gives `-XX:+UseCompactObjectHeaders` (10-15% smaller heap) and fixes the 16-second module-graph startup stall.
- Copy `user_jvm_args.txt` from this folder into the NeoForge server root.
- Copy the lines from `server.properties.7gb` into `server.properties`.
- `config/servercore/config.yml` is already tuned for 7 GB (`VIEW_DISTANCE` 8->5, `SIMULATION_DISTANCE` 5->3, `MONSTER` cap 55, dynamic brakes at 35 mspt).

## 4. Pre-Generation Strategy (Do NOT Pre-Gen Straight Through on 7 GB)
Structurify 2.0.43 leaks chunk height cache entries in RAM (~1-4 GB during heavy worldgen).
- **Best option:** Pre-generate the world on a 16/32 GB PC (`chunky start minecraft:overworld circle 0 0 5200`), then copy the `world/` folder to the 7 GB server.
- **If pre-generating on the 7 GB host:** Run `chunky` in 4 waves (`chunky pause`, restart server, `chunky continue` every ~25% / ~80,000 chunks).

## 5. Daily Restart & Live Monitoring
- Schedule a daily restart at 05:00 via `systemd` timer to flush Structurify's cache and keep long-term heap clean.
- On launch night with 5-10 players online, run:
  - `/spark tps` (target < 40 mspt)
  - `/spark gcmonitor` for 10 min (check post-GC live heap; if < 4.5 GB, you have plenty of headroom; if > 5.2 GB, drop `view-distance` to `7`).
  - `/servercore status` (verify ServerCore loaded cleanly with 0 errors).
