package com.github.pawelkrol.Afterimage
package Format

import Memory.Address
import Mode.HiRes
import Util.Histogram

/** HiRes Bitmap file format.
  *
  * @constructor create a new `HiResBitmap` image data
  * @param addr CBM file loading address
  * @param data array of file data bytes
  */
case class HiResBitmap(
  val addr: Address,
  val data: Array[Byte]
) extends Format {

  /** Memory configuration of the file format data. */
  val config = Config.HiResBitmap()

  /** Default file loading address. */
  val load = HiResBitmap.load

  /** Default length of file data bytes. */
  val size = HiResBitmap.size

  override def validate(): Unit = {
    require(
      data.length == size,
      "Invalid image data: Not a %s format".format(this.getClass.getName.split("\\.").last)
    )
  }

  validate()

  /** States that objects of this class are never equal to objects of its superclass.
    *
    * @param that the value being probed for possible equality
    * @return `true` if `this` instance can possibly equal `that`, otherwise `false`
    */
  override def canEqual(that: Any) = that.isInstanceOf[HiResBitmap]
}

/** Factory for [[com.github.pawelkrol.Afterimage.Format.HiResBitmap]] instances. */
object HiResBitmap {

  /** HiRes Bitmap file loading address (irrelevant for hires bitmap file format). */
  val load: Address = 0x0000

  /** HiRes Bitmap length of file data bytes. */
  val size = 0x1f40

  /** Creates a new `HiResBitmap` file format from `HiRes` image data.
    *
    * @param image `HiRes` image data
    * @return a new `HiResBitmap` instance with the file data determined by the image data
    */
  def apply(image: HiRes): HiResBitmap = {
    val data: Array[Byte] = image.bitmap.get()

    val fixedData: Array[Byte] = image.screen match {
      case Some(scr) => {
        // Re-map data, so that most frequent colour becomes preferred background colour:
        val histogram: Histogram = Histogram(image)
        val mostFrequentColour: Byte = histogram.mostFrequentColour

        data.grouped(8).toSeq.zip(scr.get()).map(charData => {
          val (bitmapBytes: Array[Byte], screenByte: Byte) = charData

          // If most frequent colour appears to be foreground colour and is not at the
          // same time also background colour, flip background and foreground pixels:
          val backgroundColour: Byte = (screenByte & 0x0f).toByte
          val foregroundColour: Byte = ((screenByte & 0xf0) >> 4).toByte
          if (foregroundColour == backgroundColour) {
            if (foregroundColour == mostFrequentColour)
              Array.fill(8){0x00.toByte}
            else
              Array.fill(8){0xff.toByte}
          }
          else {
            if (foregroundColour == mostFrequentColour)
              bitmapBytes.map(byte => (byte ^ 0xff).toByte)
            else
              bitmapBytes
          }
        }).flatten.toArray
      }
      case None =>
        data
    }

    HiResBitmap(load, fixedData)
  }
}
