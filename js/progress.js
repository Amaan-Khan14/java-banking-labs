// progress.js — localStorage read/write for checkbox state and progress
'use strict';

var Progress = (function () {
  var KEY = 'banking-java-labs-progress';

  function _load() {
    try {
      var raw = localStorage.getItem(KEY);
      return raw ? JSON.parse(raw) : {};
    } catch (e) {
      return {};
    }
  }

  function _save(data) {
    try {
      localStorage.setItem(KEY, JSON.stringify(data));
    } catch (e) { /* storage full or private mode */ }
  }

  function getLabData(labId) {
    var all = _load();
    if (!all[labId]) all[labId] = { sections: {}, exercises: {} };
    return all[labId];
  }

  function setSectionChecked(labId, sectionId, checked) {
    var all = _load();
    if (!all[labId]) all[labId] = { sections: {}, exercises: {} };
    all[labId].sections[sectionId] = checked;
    _save(all);
  }

  function setExerciseChecked(labId, exId, checked) {
    var all = _load();
    if (!all[labId]) all[labId] = { sections: {}, exercises: {} };
    all[labId].exercises[exId] = checked;
    _save(all);
  }

  function getLabPercent(labId, totalSections, totalExercises) {
    var d = getLabData(labId);
    var total = totalSections + totalExercises;
    if (total === 0) return 0;
    var done = 0;
    Object.values(d.sections).forEach(function (v) { if (v) done++; });
    Object.values(d.exercises).forEach(function (v) { if (v) done++; });
    return Math.round((done / total) * 100);
  }

  function getOverallPercent(labMeta) {
    var totalChecks = 0, doneChecks = 0;
    var all = _load();
    labMeta.forEach(function (lab) {
      var d = all[lab.id] || { sections: {}, exercises: {} };
      var labTotal = (lab.sectionCount || 0) + (lab.exerciseCount || 0);
      totalChecks += labTotal;
      Object.values(d.sections).forEach(function (v) { if (v) doneChecks++; });
      Object.values(d.exercises).forEach(function (v) { if (v) doneChecks++; });
    });
    if (totalChecks === 0) return 0;
    return Math.round((doneChecks / totalChecks) * 100);
  }

  function getLabStatus(labId, totalSections, totalExercises) {
    var pct = getLabPercent(labId, totalSections, totalExercises);
    if (pct === 0) return 'none';
    if (pct === 100) return 'complete';
    return 'started';
  }

  return {
    getLabData: getLabData,
    setSectionChecked: setSectionChecked,
    setExerciseChecked: setExerciseChecked,
    getLabPercent: getLabPercent,
    getOverallPercent: getOverallPercent,
    getLabStatus: getLabStatus
  };
})();
