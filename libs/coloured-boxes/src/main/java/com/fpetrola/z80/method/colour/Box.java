package com.fpetrola.z80.method.colour;

/** A box of screen pixels, edges included: what a tag covered on a frame. */
public record Box(int left, int top, int right, int bottom) {
  public Box union(Box other) {
    return new Box(Math.min(left, other.left), Math.min(top, other.top), Math.max(right, other.right), Math.max(bottom, other.bottom));
  }

  /** How far this box went, by its top-left corner, to become the other: x then y. */
  public Step stepTo(Box other) {
    return new Step(other.left - left, other.top - top);
  }

  public record Step(int dx, int dy) {
    public boolean still() {
      return dx == 0 && dy == 0;
    }
  }
}
