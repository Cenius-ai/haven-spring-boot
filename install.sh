#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

echo "=== Haven — Install ==="

# ── Fonts (self-host Figtree; skip if offline) ──
FONTS_DIR="src/main/resources/static/fonts"
mkdir -p "$FONTS_DIR"

if [ ! -f "$FONTS_DIR/figtree.css" ]; then
    echo "Downloading Figtree fonts…"
    CSS_URL="https://fonts.googleapis.com/css2?family=Figtree:wght@400;500;600;700&display=swap"
    if curl -sL --connect-timeout 10 "$CSS_URL" -o /tmp/figtree_google.css 2>/dev/null; then
        grep -o 'https://[^)]*\.woff2' /tmp/figtree_google.css | while read -r url; do
            fname=$(basename "$url" | sed 's/\?.*//')
            curl -sL --connect-timeout 10 "$url" -o "$FONTS_DIR/$fname" 2>/dev/null || true
        done
        sed 's|https://fonts.gstatic.com/s/figtree/|/fonts/|g' /tmp/figtree_google.css > "$FONTS_DIR/figtree.css"
        rm -f /tmp/figtree_google.css
        echo "Fonts downloaded."
    else
        echo "Google Fonts unreachable — using fallback system font."
        cat > "$FONTS_DIR/figtree.css" << 'EOF'
/* Figtree fallback — system sans-serif */
@font-face { font-family: 'Figtree'; src: local('system-ui'), local('sans-serif'); }
EOF
    fi
fi

# ── Compile ──
echo "Compiling project…"
mvn -q -DskipTests package
echo "Build complete. Run: mvn -q spring-boot:run"
