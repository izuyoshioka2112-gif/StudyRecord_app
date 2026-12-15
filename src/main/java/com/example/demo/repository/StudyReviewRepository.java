package com.example.demo.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.StudyReviewEntity;

public interface StudyReviewRepository extends JpaRepository<StudyReviewEntity, Integer> {
	//	リポジトリとは、JpaRepositoryの機能を使えるようにしてる
	//	StudyReviewEntityをこのリポジトリで操作するよ〜
	//	操作する主キーはIntegerだよ〜

	//	一覧の取得
	List<StudyReviewEntity> findByLoginIdOrderByDateDesc(Integer loginId);

	List<StudyReviewEntity> findByLoginIdAndDateBetween(Integer loginId, LocalDate startDate, LocalDate endDate);

	// これ以上前のデータを取得（削除するため)
	List<StudyReviewEntity> findByDateBefore(LocalDate limitDate);

	//	検索
	List<StudyReviewEntity> findByLoginIdAndMemoContainingOrderByDateDesc(Integer loginId, String keyword);
}
