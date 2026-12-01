package be.pxl.recipeservice.domain;

/** The roles of the case. The frontend sends the role of the user in the X-ROLE header. */
public enum Role {
    KLANT,
    MEDEWERKER,
    CHAUFFEUR;

    public static final String HEADER = "X-ROLE";
}
