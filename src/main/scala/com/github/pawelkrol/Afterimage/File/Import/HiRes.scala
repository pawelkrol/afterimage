package com.github.pawelkrol.Afterimage
package File.Import

import ij.ImagePlus

import Colour.Palette
import Util.Histogram

/** HiRes mode file converter.
  *
  * @constructor create a new HiRes mode file converter
  * @param backgroundColour an arbitrary background colour to appear accross an entire target image data (0x00..0x0f)
  * @param palette a default colour palette to be used during conversion process
  */
case class HiRes(
  backgroundColour: Option[Byte] = None,
  palette: Palette = Palette("default")
) extends Mode {

  /** Converts image pieces into Afterimage's `HiRes` Mode.
    *
    * @param from a two-dimensional array of 8x8 pixels large pieces of image data
    * @return a new instance of [[com.github.pawelkrol.Afterimage.Mode.HiRes]] class
    */
  def createImage(from: Seq[Seq[Piece]]): Mode.CBM = {

    // If no explicit "backgroundColour" has been provided, we select the most frequent image colour as the best one:
    val histogram: Histogram = buildHistogram(from, palette)
    val bestBackgroundColour: Byte = backgroundColour match {
      case Some(colour) => colour
      case None => histogram.mostFrequentColour
    }

    // Convert each piece into a 8x8 char data separately:
    val chars = from.map(pieces => {
      pieces.map(piece => {
        // If bestBackgroundColour is not among two most frequent colours in the piece, we have to ignore it:
        val pieceHistogram: Histogram = buildHistogram(Seq(Seq(piece)), palette)
        val mostFrequentColours: Seq[Byte] = pieceHistogram.sortedByFrequency.take(2)
        val appliedBackgroundColour: Option[Byte] =
          if (mostFrequentColours.size == 1 || mostFrequentColours.contains(bestBackgroundColour))
            Some(bestBackgroundColour)
          else
            backgroundColour

        piece.toHiRes(palette, appliedBackgroundColour)
      })
    })

    // Flatten chars array, so that it is first ordered by columns, and then by rows:
    val sortedChars = (0 until chars(0).length).flatMap(number => {
      chars.map(column => {
        column(number)
      })
    })

    val bitmapData = sortedChars.flatMap(_._1).toArray
    val screenData = sortedChars.map(_._2).toArray

    Mode.HiRes(
      bitmap = bitmapData,
      screen = screenData
    )
  }

  def canEqual(that: Any) = that.isInstanceOf[HiRes]

  override def equals(other: Any) = other match {
    case that: HiRes =>
      that.canEqual(this) && this.palette == that.palette
    case _ =>
      false
  }
}
