#!/usr/bin/env bash
set -euo pipefail
config="${NEXTCONFIG_DIR:-$(cd "$(dirname "$0")/.." && pwd)/nextconfig}"
exec bash "$config/harran.edu.tr/NextVoice/run.sh" "$@"
