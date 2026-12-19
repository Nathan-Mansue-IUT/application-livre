package fr.but.bibliotheque.domain.model;

/** Why a volume appears in the shopping list. */
public enum ShoppingReason {
    /** A gap in the owned volumes of the series. */
    MISSING,
    /** The volume following the last owned one. */
    NEXT
}
