package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.ReviewLabelId;
import com.example.demo.entity.ReviewLavelEntity;

public interface ReviewLabelRepository extends JpaRepository<ReviewLavelEntity, ReviewLabelId> {
	// labelが削除されたら記録したものもばいばい
	void deleteById_StudyId(Integer studyId);

	void deleteById_ReviewId(Integer reviewId);

	//	登録した一覧取得
	List<ReviewLavelEntity> findById_ReviewId(Integer reviewId);

	List<ReviewLavelEntity> findById_StudyId(Integer studyId);
}
