/**
 * Énumération EtatCourse (Q1) : les 3 états possibles d'une course.
 * Une enum est une liste fermée de valeurs : impossible d'en inventer une autre.
 */
public enum EtatCourse {
    CONFIGURATION,  // course créée : on peut encore inscrire des voitures
    EN_COURS,       // course démarrée : les voitures avancent tour par tour
    TERMINEE        // toutes les voitures sont arrivées : le résultat existe
}
