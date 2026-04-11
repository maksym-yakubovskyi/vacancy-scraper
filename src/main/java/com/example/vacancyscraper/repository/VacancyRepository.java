package com.example.vacancyscraper.repository;

import com.example.vacancyscraper.model.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface VacancyRepository extends JpaRepository<Vacancy, Long>, JpaSpecificationExecutor<Vacancy> {
    List<Vacancy> findByInternalLinkIn(List<String> links);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM Vacancy v WHERE v.internalLink NOT IN :links")
    void deleteAllNotIn(@Param("links") Set<String> links);
}
