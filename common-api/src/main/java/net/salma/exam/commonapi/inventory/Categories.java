package net.salma.exam.commonapi.inventory;

import java.util.List;

/**
 * Réponse typée des requêtes de liste. Une List brute ne conserve pas le type de ses éléments quand
 * Jackson la transporte par Axon Server (gRPC) : ce conteneur garde les CategoryDTO typés.
 */
public record Categories(List<CategoryDTO> items) {
}
