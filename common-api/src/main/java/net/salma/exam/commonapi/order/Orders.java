package net.salma.exam.commonapi.order;

import java.util.List;

/**
 * Réponse typée des requêtes de liste. Une List brute ne conserve pas le type de ses éléments quand
 * Jackson la transporte par Axon Server (gRPC) : ce conteneur garde les OrderDTO typés.
 */
public record Orders(List<OrderDTO> items) {
}
