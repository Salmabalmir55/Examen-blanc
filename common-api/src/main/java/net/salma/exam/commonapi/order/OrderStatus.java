package net.salma.exam.commonapi.order;

import java.util.Map;
import java.util.Set;

/**
 * Cycle de vie d'une commande :
 * CREEE -> ACTIVEE -> EN_PREPARATION -> EXPEDIEE -> LIVREE,
 * avec ABANDONNEE possible tant que la commande n'est pas expédiée.
 */
public enum OrderStatus {
    CREEE,
    ACTIVEE,
    ABANDONNEE,
    EN_PREPARATION,
    EXPEDIEE,
    LIVREE;

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            CREEE, Set.of(ACTIVEE, ABANDONNEE),
            ACTIVEE, Set.of(EN_PREPARATION, ABANDONNEE),
            EN_PREPARATION, Set.of(EXPEDIEE, ABANDONNEE),
            EXPEDIEE, Set.of(LIVREE),
            LIVREE, Set.of(),
            ABANDONNEE, Set.of());

    public boolean canMoveTo(OrderStatus next) {
        return TRANSITIONS.get(this).contains(next);
    }
}
