# ==============================================================================
# STAGE 0 — No custom ProGuard / R8 hardening rules yet!
# In Stage 1 we will:
#   1. Enable isMinifyEnabled = true + isShrinkResources = true + R8 Full Mode
#   2. Keep ONLY minimal required models (avoid wide -keep com.mahmoud.** rules)
#   3. Strip android.util.Log debug calls in Release via -assumenosideeffects
# ==============================================================================
