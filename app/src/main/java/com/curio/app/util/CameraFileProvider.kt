package com.curio.app.util

import androidx.core.content.FileProvider

/**
 * Named subclass of FileProvider so the manifest authority can be tied to this package.
 * All real logic lives in the parent class; this declaration is required by Android.
 */
class CameraFileProvider : FileProvider()
