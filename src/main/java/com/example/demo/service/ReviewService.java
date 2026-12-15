package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.ReviewLabelId;
import com.example.demo.entity.ReviewLavelEntity;
import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.entity.StudyReviewEntity;
import com.example.demo.repository.ReviewLabelRepository;
import com.example.demo.repository.StudyLabelRepository;
import com.example.demo.repository.StudyReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {
	private final SaveDateService saveDateService;
	private final ReviewLabelRepository reviewLabelRepository;
	private final StudyReviewRepository studyReviewRepository;
	private final StudyLabelRepository studyLabelRepository;

	private void setDate(StudyReviewEntity reviewEntity, Integer loginId, LocalDate studyDate, String memo) {
		saveDateService.setDate(studyReviewRepository, reviewEntity, loginId, studyDate, memo);
	}

	private void setLabels(Integer reviewId, List<Integer> labelId) {
		if (labelId == null) {
			labelId = List.of();
			//			これを書かないと、まず空っぽの箱すら出来上がらない
		}
		for (Integer study_id : labelId) {
			ReviewLabelId id = new ReviewLabelId();
			id.setReviewId(reviewId);
			id.setStudyId(study_id);
			ReviewLavelEntity entity = new ReviewLavelEntity();
			entity.setId(id);
			reviewLabelRepository.save(entity);
		}
	}

	//	振り返り追加
	public void addReview(Integer loginId, LocalDate date, List<Integer> labelId, String reviewMemo) {
		StudyReviewEntity entity = new StudyReviewEntity();
		setDate(entity, loginId, date, reviewMemo);

		Integer reviewId = entity.getId();
		setLabels(reviewId, labelId);
	}

	// 振り返り一覧を取得
	public List<StudyReviewEntity> getReviews(Integer loginId) {
		return studyReviewRepository.findByLoginIdOrderByDateDesc(loginId);
	}

	public List<StudyLabelEntity> getLabels(Integer reviewId) {
		//		中間テーブルからIdを２つ丸々持ってくる
		List<ReviewLavelEntity> reviewLabels = reviewLabelRepository.findById_ReviewId(reviewId);
		//		ラベルIDだけ取り出す
		List<Integer> labelIds = reviewLabels.stream().map(entity -> entity.getId().getStudyId()).toList();
		//		ラベル自体を返す
		return studyLabelRepository.findByIdIn(labelIds);
	}

	@Transactional
	public void deleteReview(Integer reviewId) {
		reviewLabelRepository.deleteById_ReviewId(reviewId);
		studyReviewRepository.deleteById(reviewId);
	}

	@Transactional
	public void deleteOldReviews(LocalDate limitDate) {

		//		設定したDateより前のデータを取得する
		List<StudyReviewEntity> oldReviews = studyReviewRepository.findByDateBefore(limitDate);
		if (!oldReviews.isEmpty()) {
			//		これでIdだけ取り出す
			List<Integer> reviewIds = oldReviews.stream()
					.map(StudyReviewEntity::getId)
					.toList();

			for (Integer reviewId : reviewIds) {
				deleteReview(reviewId);
			}
		}
	}

}
