package com.github.pawelkrol.Afterimage
package Util

import Colour.{Colour, Palette}
import File.Import.Piece

class Histogram(
  data: Map[Colour, Int],
  palette: Palette
) {

  val sortedByFrequency: Seq[Byte] = data.keys.toSeq.sortWith((a, b) => data(a) > data(b)).map(palette.get(_).toByte)

  val mostFrequentColour: Byte = sortedByFrequency.head
}

object Histogram {

  def apply(
    pieces: Seq[Seq[Piece]],
    palette: Palette,
  ) = {

    val data: Map[Colour, Int] =
      pieces.flatten.foldLeft[Map[Colour, Int]](Map[Colour, Int]())({ case (data, piece) => {
        piece.getPixels.flatten.foldLeft[Map[Colour, Int]](data)({ case (hist, colour) => {
          hist.updatedWith(colour) {
            case Some(count) => Some(count + 1)
            case None => Some(1)
          }
        } })
      } })

    new Histogram(data, palette)
  }
}
