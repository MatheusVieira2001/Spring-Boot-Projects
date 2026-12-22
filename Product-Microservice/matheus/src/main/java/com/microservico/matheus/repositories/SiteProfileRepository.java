package com.microservico.matheus.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microservico.matheus.model.SiteProfile;

public interface SiteProfileRepository extends JpaRepository<SiteProfile, Long> {
}
