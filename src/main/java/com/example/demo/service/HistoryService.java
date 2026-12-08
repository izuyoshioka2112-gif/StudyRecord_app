package com.example.demo.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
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
	public Map<String, Integer> getLabelCount(Integer loginId) {

		LocalDate endDate = LocalDate.now();
		LocalDate startDate = endDate.minusDays(29);

		//		振り返りデータ一覧
		List<StudyReviewEntity> reviewList = studyReviewRepository.findByLoginIdAndDateBetween(loginId, startDate,
				endDate);

		Map<String, Set<LocalDate>> labelDateMap = new HashMap<>();
		for (StudyReviewEntity review : reviewList) {

			// Reviewに紐づくラベルを取得
			List<ReviewLavelEntity> reviewLabels = reviewLabelRepository.findById_ReviewId(review.getId());

			for (ReviewLavelEntity label : reviewLabels) {

				// ラベルの名前を取得
				StudyLabelEntity labels = labelRepository.findById(label.getId().getStudyId())
						.orElseThrow();
				// ラベル名ごとに日付を保存
				labelDateMap
						.computeIfAbsent(labels.getLabelName(), key -> new HashSet<>())
						.add(review.getDate());
			}
		}
		// 使用日数に変換
		Map<String, Integer> labelCount = new HashMap<>();
		//		自分でname, datesと名前つけてるよ〜
		labelDateMap.forEach((name, dates) -> labelCount.put(name, dates.size()));

		return labelCount;
	}

}
