package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.repository.RecordLabelRepository;
import com.example.demo.repository.ReviewLabelRepository;
import com.example.demo.repository.StudyLabelRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class StudyLabelService {

	private final StudyLabelRepository repository;
	private final RecordLabelRepository recordLabelRepository;
	private final ReviewLabelRepository reviewLabelRepository;

	//	ラベル追加クラス
	public void addLabel(Integer loginId, String labelName) {
		StudyLabelEntity entity = new StudyLabelEntity();
		entity.setLoginId(loginId);
		entity.setLabelName(labelName);

		repository.save(entity);
		// Serviceの引数として受け取った値をEntityにセットして、そのEntityをRepository経由でDBに保存する
	}

	//	ラベル削除クラス
	@Transactional
	public void daleteLabel(Integer id) {
		//		StudyRecordから
		recordLabelRepository.deleteById_StudyId(id);

		//		StudyReviewから
		reviewLabelRepository.deleteById_StudyId(id);

		//		ラベル一覧から
		repository.deleteById(id);
	}

	public List<StudyLabelEntity> getLabels(Integer loginId) {
		return repository.findByLoginId(loginId);
	}

}
