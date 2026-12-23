package com.hippo.ehviewer.image

import android.graphics.Bitmap
import android.hardware.HardwareBuffer

external fun detectBorder(bitmap: Bitmap): IntArray
external fun hasQrCode(bitmap: Bitmap): Boolean
external fun copyBitmapToAHB(src: Bitmap, dst: HardwareBuffer, x: Int, y: Int)
