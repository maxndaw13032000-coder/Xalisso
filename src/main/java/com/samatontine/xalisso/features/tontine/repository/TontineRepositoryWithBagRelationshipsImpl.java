package com.samatontine.xalisso.features.tontine.repository;

import com.samatontine.xalisso.domain.Tontine;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

/**
 * Utility repository to load bag relationships based on https://vladmihalcea.com/hibernate-multiplebagfetchexception/
 */
public class TontineRepositoryWithBagRelationshipsImpl implements TontineRepositoryWithBagRelationships {

    private static final String ID_PARAMETER = "id";
    private static final String TONTINES_PARAMETER = "tontines";

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<Tontine> fetchBagRelationships(Optional<Tontine> tontine) {
        return tontine.map(this::fetchUserProfiles);
    }

    @Override
    public Page<Tontine> fetchBagRelationships(Page<Tontine> tontines) {
        return new PageImpl<>(fetchBagRelationships(tontines.getContent()), tontines.getPageable(), tontines.getTotalElements());
    }

    @Override
    public List<Tontine> fetchBagRelationships(List<Tontine> tontines) {
        return Optional.of(tontines).map(this::fetchUserProfiles).orElse(Collections.emptyList());
    }

    Tontine fetchUserProfiles(Tontine result) {
        return entityManager
            .createQuery("select tontine from Tontine tontine left join fetch tontine.userProfiles where tontine.id = :id", Tontine.class)
            .setParameter(ID_PARAMETER, result.getId())
            .getSingleResult();
    }

    List<Tontine> fetchUserProfiles(List<Tontine> tontines) {
        HashMap<Object, Integer> order = new HashMap<>();
        IntStream.range(0, tontines.size()).forEach(index -> order.put(tontines.get(index).getId(), index));
        List<Tontine> result = entityManager
            .createQuery(
                "select tontine from Tontine tontine left join fetch tontine.userProfiles where tontine in :tontines",
                Tontine.class
            )
            .setParameter(TONTINES_PARAMETER, tontines)
            .getResultList();
        Collections.sort(result, (o1, o2) -> Integer.compare(order.get(o1.getId()), order.get(o2.getId())));
        return result;
    }
}
