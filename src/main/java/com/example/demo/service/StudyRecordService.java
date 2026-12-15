package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.RecordLabelEntity;
import com.example.demo.entity.RecordLabelId;
import com.example.demo.entity.StudyLabelEntity;
import com.example.demo.entity.Study_recordEntity;
import com.example.demo.repository.RecordLabelRepository;
import com.example.demo.repository.StudyLabelRepository;
import com.example.demo.repository.StudyRecordRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyRecordService {

	private final SaveDateService saveDateService;
	private final StudyRecordRepository studyRecordRepository;
	private final RecordLabelRepository recordLabelRepository;
	private final StudyLabelRepository studyLabelRepository;

	//	保存用道具
	private void setDate(Study_recordEntity recordEntity, Integer loginId, LocalDate studyDate, String memo) {
		saveDateService.setDate(studyRecordRepository, recordEntity, loginId, studyDate, memo);
	}

	private void satLabels(Integer recordId, List<Integer> labelId) {
		for (Integer study_id : labelId) {
			RecordLabelId id = new RecordLabelId();
			id.setRecordId(recordId);
			id.setStudyId(study_id);
			RecordLabelEntity entity = new RecordLabelEntity();
			entity.setId(id); // 複合主キーとして仮保存
			recordLabelRepository.save(entity);
		}
	}

	//	追加
	public void addRecord(Integer loginId, LocalDate studyDate, List<Integer> labelId, String memo) {

		Study_recordEntity recordEntity = new Study_recordEntity();
		setDate(recordEntity, loginId, studyDate, memo);

		// 保存した記録のID
		Integer recordId = recordEntity.getId();

		satLabels(recordId, labelId);

	}

	//	リポジトリでDBのデータを引っ張ってきて、コントローラーに返してる
	public List<Study_recordEntity> getRecords(Integer loginId) {
		return studyRecordRepository.findByLoginIdOrderByDateAsc(loginId);
	}

	@Transactional //	2つのDB削除を安全な1セットとして実行するため
	public void deleteRcord(Integer recordId) {
		recordLabelRepository.deleteById_RecordId(recordId);
		studyRecordRepository.deleteById(recordId);
	}

	public Study_recordEntity getRecord(Integer recordId) {
		return studyRecordRepository.findById(recordId).orElseThrow();
	}

	public List<Integer> getLabelIds(Integer recordId) {
		List<RecordLabelEntity> list = recordLabelRepository.findById_RecordId(recordId);
		return list.stream().map(x -> x.getId().getStudyId()).toList();
		// 中間テーブルからrecordidに紐付いてるlabelをリストにして返す
	}

	public List<StudyLabelEntity> getLabelsByRecordId(Integer recordId) {

		// この記録に付いているラベルIDを取得
		List<RecordLabelEntity> recordLabels = recordLabelRepository.findById_RecordId(recordId);

		// ラベルIDだけ取り出す
		List<Integer> labelIds = recordLabels.stream().map(x -> x.getId().getStudyId()).toList();

		// そのIDのラベルを取得
		return studyLabelRepository.findByIdIn(labelIds);
	}

	@Transactional
	public void upgateRecord(Integer recordId, Integer loginId, LocalDate studyDate, List<Integer> labelId,
			String memo) {
		//		元々あるデータをレコードIDから引っ張ってくる
		Study_recordEntity recordEntity = studyRecordRepository.findById(recordId).orElseThrow();
		setDate(recordEntity, loginId, studyDate, memo);
		recordLabelRepository.deleteById_RecordId(recordId);
		satLabels(recordId, labelId);

	}

	@Transactional
	public void deleteOldRecords(LocalDate limitDate) {
		//		設定したDateより前のデータを取得する
		List<Study_recordEntity> oldReviews = studyRecordRepository.findByDateBefore(limitDate);
		if (!oldReviews.isEmpty()) {
			//		これでIdだけ取り出す
			List<Integer> reviewIds = oldReviews.stream()
					.map(Study_recordEntity::getId)
					.toList();

			for (Integer reviewId : reviewIds) {
				deleteRcord(reviewId);
			}
		}
	}

}
