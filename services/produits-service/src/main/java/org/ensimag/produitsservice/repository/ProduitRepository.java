package org.ensimag.produitsservice.repository;

import org.ensimag.produitsservice.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
    // Spring Data JPA génère automatiquement les méthodes CRUD
}