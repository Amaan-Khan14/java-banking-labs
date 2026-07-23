// loader.js — fetch MD files and Java source files (skeleton + solution)
'use strict';

var Loader = (function () {

  var LABS = [
    { id:'lab01', num:1,  title:'Account Hierarchy',           phase:'Inheritance & Polymorphism',  pkg:'inheritance',  mainFile:'Lab01_AccountHierarchy.java',      testFile:'Lab01_AccountHierarchy_Test.java',      domainFiles:['BankAccount.java','SavingsAccount.java','CurrentAccount.java'] },
    { id:'lab02', num:2,  title:'Interest Day',                 phase:'Inheritance & Polymorphism',  pkg:'inheritance',  mainFile:'Lab02_InterestDay.java',            testFile:'Lab02_InterestDay_Test.java',            domainFiles:['BankAccount.java','SavingsAccount.java','CurrentAccount.java'] },
    { id:'lab03', num:3,  title:'Financial Contracts',          phase:'Interfaces & Contracts',      pkg:'interfaces',   mainFile:'Lab03_FinancialContracts.java',     testFile:'Lab03_FinancialContracts_Test.java',     domainFiles:['Account.java','InterestBearing.java','Taxable.java','SavingsAccount.java','CurrentAccount.java','FixedDepositAccount.java'] },
    { id:'lab04', num:4,  title:'Programming to Interfaces',    phase:'Interfaces & Contracts',      pkg:'interfaces',   mainFile:'Lab04_ProcessContracts.java',       testFile:'Lab04_ProcessContracts_Test.java',       domainFiles:['Account.java','InterestBearing.java','Taxable.java','SavingsAccount.java','CurrentAccount.java','FixedDepositAccount.java'] },
    { id:'lab05', num:5,  title:'Ledger & Lookup',              phase:'Collections',                 pkg:'collections',  mainFile:'Lab05_LedgerLookup.java',           testFile:'Lab05_LedgerLookup_Test.java',           domainFiles:['Account.java','Transaction.java'] },
    { id:'lab06', num:6,  title:'Audit & Fraud Detection',      phase:'Collections',                 pkg:'collections',  mainFile:'Lab06_AuditFraud.java',             testFile:'Lab06_AuditFraud_Test.java',             domainFiles:['Transaction.java'] },
    { id:'lab07', num:7,  title:'Pluggable Fee Engine',         phase:'Lambdas & Functional',        pkg:'lambdas',      mainFile:'Lab07_FeeEngine.java',              testFile:'Lab07_FeeEngine_Test.java',              domainFiles:['Transaction.java'] },
    { id:'lab08', num:8,  title:'Transaction Analysis',         phase:'Lambdas & Functional',        pkg:'lambdas',      mainFile:'Lab08_TransactionAnalysis.java',    testFile:'Lab08_TransactionAnalysis_Test.java',    domainFiles:['Transaction.java'] },
    { id:'lab09', num:9,  title:'Concurrent Banking',           phase:'Concurrency & Modern Java',   pkg:'concurrency',  mainFile:'Lab09_ConcurrentBanking.java',      testFile:'Lab09_ConcurrentBanking_Test.java',      domainFiles:[] },
    { id:'lab10', num:10, title:'Modern Java Refactor',         phase:'Concurrency & Modern Java',   pkg:'concurrency',  mainFile:'Lab10_ModernRefactor.java',         testFile:'Lab10_ModernRefactor_Test.java',         domainFiles:[] }
  ];

  function getLabMeta(id) {
    return LABS.find(function (l) { return l.id === id; }) || null;
  }

  function getAllLabs() { return LABS; }

  function fetchText(url) {
    return fetch(url).then(function (r) {
      if (!r.ok) throw new Error('Failed to load: ' + url + ' (HTTP ' + r.status + ')');
      return r.text();
    });
  }

  function loadMd(labId) {
    return fetchText('content/' + labId + '.md');
  }

  // Load skeleton Java files from java/labXX/
  function loadJavaFiles(labId) {
    var meta = getLabMeta(labId);
    if (!meta) return Promise.resolve([]);

    var base = 'java/' + labId + '/';
    var tasks = [];

    tasks.push(
      fetchText(base + meta.mainFile).then(function (code) {
        return { name: meta.mainFile, code: code, isTest: false, isDomain: false };
      }).catch(function () { return null; })
    );

    meta.domainFiles.forEach(function (f) {
      tasks.push(
        fetchText(base + f).then(function (code) {
          return { name: f, code: code, isTest: false, isDomain: true };
        }).catch(function () { return null; })
      );
    });

    tasks.push(
      fetchText(base + meta.testFile).then(function (code) {
        return { name: meta.testFile, code: code, isTest: true, isDomain: false };
      }).catch(function () { return null; })
    );

    return Promise.all(tasks).then(function (results) {
      return results.filter(function (r) { return r !== null; });
    });
  }

  // Load solution Java files from solutions/labXX/
  function loadSolutionFiles(labId) {
    var meta = getLabMeta(labId);
    if (!meta) return Promise.resolve([]);

    var base = 'solutions/' + labId + '/';
    var tasks = [];

    tasks.push(
      fetchText(base + meta.mainFile).then(function (code) {
        return { name: meta.mainFile, code: code, isTest: false, isDomain: false };
      }).catch(function () { return null; })
    );

    meta.domainFiles.forEach(function (f) {
      tasks.push(
        fetchText(base + f).then(function (code) {
          return { name: f, code: code, isTest: false, isDomain: true };
        }).catch(function () { return null; })
      );
    });

    tasks.push(
      fetchText(base + meta.testFile).then(function (code) {
        return { name: meta.testFile, code: code, isTest: true, isDomain: false };
      }).catch(function () { return null; })
    );

    return Promise.all(tasks).then(function (results) {
      return results.filter(function (r) { return r !== null; });
    });
  }

  return {
    getAllLabs: getAllLabs,
    getLabMeta: getLabMeta,
    loadMd: loadMd,
    loadJavaFiles: loadJavaFiles,
    loadSolutionFiles: loadSolutionFiles
  };
})();
