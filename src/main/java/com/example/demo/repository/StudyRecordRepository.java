package com.example.demo.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Study_recordEntity;

public interface StudyRecordRepository extends JpaRepository<Study_recordEntity, Integer> {

	List<Study_recordEntity> findByLoginIdOrderByDateAsc(Integer loginId);
	// リストとしてコントローラーから取り出す用

	List<Study_recordEntity> findByDateBefore(LocalDate limitDate);
}