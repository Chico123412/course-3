package lab14.service;

/** Предмет каталогу. */
record Item(String id, String name, Kind kind, int healing) {
    enum Kind { WEAPON, POTION, ARMOR }
}
