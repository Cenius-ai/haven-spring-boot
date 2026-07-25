# INSTALL — Haven

Step‑by‑step setup guide.

## One-command setup

```bash
bash install.sh
```

This script:

1. Downloads **Figtree** font files to `src/main/resources/static/fonts/` (self‑hosted — no CDN dependency at runtime)
2. Compiles the Spring Boot project (`mvn -q -DskipTests package`), warming the local Maven cache

The script is **idempotent** — safe to re‑run; fonts are skipped if already present.

## What install.sh does NOT do

- It does **not** start the server — the server is started separately.
- It does **not** require any environment variables — the app boots with sensible defaults.
- It does **not** seed the database — seeding happens on first application boot.

## Manual alternative

```bash
# Download fonts (optional — app degrades gracefully with system font fallback)
mkdir -p src/main/resources/static/fonts
curl -sL "https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600;700&display=swap" -o /tmp/figtree.css
grep -o 'https://[^)]*\.woff2' /tmp/figtree.css | while read url; do
  curl -sL "$url" -o "src/main/resources/static/fonts/$(basename "$url" | sed 's/\?.*//')"
done
sed 's|https://fonts.gstatic.com/s/figtree/|/fonts/|g' /tmp/figtree.css > src/main/resources/static/fonts/figtree.css

# Compile
mvn -q -DskipTests package
```

## Running the app

```bash
mvn -q spring-boot:run
```

The server binds `0.0.0.0:8080` (override with `PORT=3000 mvn -q spring-boot:run`).
