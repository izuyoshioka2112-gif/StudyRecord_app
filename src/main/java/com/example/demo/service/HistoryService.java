package com.example.demo.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.example.demo.entity.ReviewLavelEntity;
import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.entity.StudyReviewEntity;
import com.example.demo.repository.ReviewLabelRepository;
import com.example.demo.repository.StudyLabelRepository;
import com.example.demo.repository.StudyReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistoryService {

	private final ReviewService reviewService;
	private final StudyReviewRepository studyReviewRepository;
	private final StudyLabelRepository labelRepository;
	private final ReviewLabelRepository reviewLabelRepository;

	public void setMenuData(Model model, Integer loginId) {

		//		振り返り一覧
		List<StudyReviewEntity> studyList = reviewService.getReviews(loginId);

		Map<Integer, List<StudyLabelEntity>> labelMap = new HashMap<>();
		for (StudyReviewEntity study : studyList) {
			List<StudyLabelEntity> labels = reviewService.getLabels(study.getId());
			if (labels == null) {
				labels = List.of();
			}
			labelMap.put(study.getId(), labels);
		}

		model.addAttribute("studyList", studyList);
		model.addAttribute("labelMap", labelMap);

	}

	//	30日間のデータから、ラベルとセットで日数を返す
	public Map<Integer, Map<String, Integer>> getLabelCount(Integer loginId) {

		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusDays(89);

		//		振り返りデータ一覧
		List<StudyReviewEntity> reviewList = studyReviewRepository.findByLoginIdAndDateBetween(loginId, startDate,
				endDate);

		Map<Integer, Map<String, Set<LocalDate>>> labelDateMap = new LinkedHashMap<>();
		labelDateMap.put(30, new LinkedHashMap<>());
		labelDateMap.put(60, new LinkedHashMap<>());
		labelDateMap.put(90, new LinkedHashMap<>());

		for (StudyReviewEntity review : reviewList) {

			LocalDate date = review.getDate();

			Integer period;

			if (!date.isAfter(endDate.minusDays(60))) {
				period = 90;
			} else if (!date.isAfter(endDate.minusDays(30))) {
				period = 60;
			} else {
				period = 30;
			}

			// Reviewに紐づくラベルを取得
			List<ReviewLavelEntity> reviewLabels = reviewLabelRepository.findById_ReviewId(review.getId());

			for (ReviewLavelEntity label : reviewLabels) {

				// ラベルの名前を取得
				StudyLabelEntity labels = labelRepository.findById(label.getId().getStudyId())
						.orElseThrow();
				// ラベル名ごとに日付を保存
				labelDateMap.get(period)
						.computeIfAbsent(labels.getLabelName(), key -> new HashSet<>())
						.add(date);
			}
		}
		// 使用日数に変換
		Map<Integer, Map<String, Integer>> result = new LinkedHashMap<>();
		labelDateMap.forEach((period, labelMap) -> {
			Map<String, Integer> labelCount = new LinkedHashMap<>();
			//		自分でname, datesと名前つけてるよ〜
			labelMap.forEach((name, dates) -> labelCount.put(name, dates.size()));
			result.put(period, labelCount);
		});
		return result;
	}

	//	指定した一件を返す
	public StudyReviewEntity getReview(Integer reviewId) {
		return studyReviewRepository.findById(reviewId).orElseThrow();
	}

	public void labelSearch(Model model, Integer studyId) {
		// ラベルIDから紐づいているReviewLabel（中間テーブル）を取得
		List<ReviewLavelEntity> reviewLabels = reviewLabelRepository.findById_StudyId(studyId);

		//		reviewIdを格納
		List<Integer> reviewIds = new ArrayList<>();
		for (ReviewLavelEntity reviewLabel : reviewLabels) {
			reviewIds.add(reviewLabel.getId().getReviewId());
		}

		List<StudyReviewEntity> reviewList = new ArrayList<>();
		for (Integer reviewId : reviewIds) {
			reviewList.add(getReview(reviewId));
		}
		// 各振り返りに紐づくラベルをすべて取得
		Map<Integer, List<StudyLabelEntity>> labelMap = new HashMap<>();

		for (StudyReviewEntity review : reviewList) {
			List<StudyLabelEntity> labels = reviewService.getLabels(review.getId());

			if (labels == null) {
				labels = List.of();
			}

			labelMap.put(review.getId(), labels);
		}
		reviewList.sort(
				(a, b) -> b.getDate().compareTo(a.getDate()));
		model.addAttribute("searchList", reviewList);
		model.addAttribute("searchLabelMap", labelMap);
	}

	public void memoSearch(Model model, Integer loginId, String keyword) {

		//		文字が含まれてるIDを取得
		List<StudyReviewEntity> reviewList = studyReviewRepository
				.findByLoginIdAndMemoContainingOrderByDateDesc(loginId, keyword);// 日付が新しい順に並び替え
		Map<Integer, List<StudyLabelEntity>> labelMap = new HashMap<>();
		for (StudyReviewEntity review : reviewList) {
			List<StudyLabelEntity> labels = reviewService.getLabels(review.getId());

			labelMap.put(review.getId(), labels);
		}
		reviewList.sort(
				(a, b) -> b.getDate().compareTo(a.getDate()));

		model.addAttribute("searchList", reviewList);
		model.addAttribute("searchLabelMap", labelMap);
	}

}
