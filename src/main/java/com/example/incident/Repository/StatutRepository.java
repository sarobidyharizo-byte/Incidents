package com.example.incident.Repository;

import com.example.incident.Model.Statut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatutRepository extends JpaRepository<Statut, String> {

    List<Statut> findByEstFinal(String estFinal);

    List<Statut> findAllByOrderByOrdreAsc();
}
