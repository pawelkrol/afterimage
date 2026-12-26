package com.github.pawelkrol.Afterimage
package Util

import Colour.Palette
import File.Import.Piece
import Mode.HiRes

class Histogram(
  data: Map[Byte, Int],
) {

  val sortedByFrequency: Seq[Byte] = data.keys.toSeq.sortWith((a, b) => data(a) > data(b))

  val mostFrequentColour: Byte = sortedByFrequency.head
}

object Histogram {

  def apply(
    hiRes: HiRes,
  ) = {
    val data: Map[Byte, Int] = (0 until 320).zip(0 until 200).foldLeft[Map[Byte, Int]](Map[Byte, Int]())({ case (data, pixel) => {
      val (x: Int, y: Int) = pixel
      val colour: Byte = hiRes.pixel(x, y)
      data.updatedWith(colour) {
        case Some(count) => Some(count + 1)
        case None => Some(1)
      }
    } })

    new Histogram(data)
  }

  def apply(
    pieces: Seq[Seq[Piece]],
    palette: Palette,
  ) = {

    val data: Map[Byte, Int] =
      pieces.flatten.foldLeft[Map[Byte, Int]](Map[Byte, Int]())({ case (data, piece) => {
        piece.getPixels.flatten.foldLeft[Map[Byte, Int]](data)({ case (hist, colour) => {
          hist.updatedWith(palette.get(colour).toByte) {
            case Some(count) => Some(count + 1)
            case None => Some(1)
          }
        } })
      } })

    new Histogram(data)
  }
}
