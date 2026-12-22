package com.fpetrola.oozx.speccy.tools.map;

/**
 * What the map found of the game, as plain text and numbers: the cells of the player and of the room, how, the rooms and
 * their ways out, the area played. An empty text is "not known yet".
 */
record MapFound(String playerX, String playerY, String foundBy, String roomCells, int rooms, int leapRooms, int exits,
                String lastWayOut, int[] playArea, boolean playerKnown, String mappingAgain, String deduction,
                String colours) {
  static final MapFound NOTHING = new MapFound("", "", "", "[]", 0, 0, 0, "", new int[0], false, "", "", "");
}
