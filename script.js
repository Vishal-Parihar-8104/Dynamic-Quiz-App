// ====== QUIZ DATA ======
const quizData = {
  general: {
    easy: [
      {
        q: "What is the capital of India?",
        options: ["Delhi", "Mumbai", "Kolkata", "Chennai"],
        answer: 0
      },
      {
        q: "Which planet is known as the Red Planet?",
        options: ["Earth", "Mars", "Jupiter", "Venus"],
        answer: 1
      }
    ],
    medium: [
      {
        q: "Who wrote 'Wings of Fire'?",
        options: ["APJ Abdul Kalam", "Chetan Bhagat", "Arundhati Roy", "Narendra Modi"],
        answer: 0
      }
    ],
    hard: [
      {
        q: "What is the smallest prime number?",
        options: ["0", "1", "2", "3"],
        answer: 2
      }
    ]
  },

  tech: {
    easy: [
      {
        q: "HTML stands for?",
        options: [
          "HighText Machine Language",
          "HyperText Markup Language",
          "HyperTool Multi Language",
          "None"
        ],
        answer: 1
      }
    ],
    medium: [
      {
        q: "JS is _____?",
        options: ["Language", "Library", "Framework", "None"],
        answer: 0
      }
    ],
    hard: [
      {
        q: "React is maintained by?",
        options: ["Google", "Microsoft", "Facebook (Meta)", "Amazon"],
        answer: 2
      }
    ]
  }
};

// ====== VARIABLES ======
let questions = [];
let current = 0;
let userAnswers = [];
let timer;
let timePerQ = [];
let timeLeft = 20;

// ====== DOM ELEMENTS ======
const startBtn = document.getElementById("startBtn");
const quizArea = document.getElementById("quizArea");
const resultArea = document.getElementById("resultArea");
const qIndex = document.getElementById("qIndex");
const questionText = document.getElementById("questionText");
const optionsList = document.getElementById("optionsList");
const timeRemaining = document.getElementById("timeRemaining");
const prevBtn = document.getElementById("prevBtn");
const nextBtn = document.getElementById("nextBtn");
const submitBtn = document.getElementById("submitBtn");

// Result elements
const totalQ = document.getElementById("totalQ");
const correctCount = document.getElementById("correctCount");
const incorrectCount = document.getElementById("incorrectCount");
const scorePercent = document.getElementById("scorePercent");

// Circles
const correctPercentText = document.getElementById("correctPercentText");
const wrongPercentText = document.getElementById("wrongPercentText");

// Time chart
let timeChart;

// ====== START QUIZ ======
startBtn.onclick = () => {
  const cat = document.getElementById("categorySelect").value;
  const diff = document.getElementById("difficultySelect").value;

  questions = quizData[cat][diff];

  if (!questions.length) {
    alert("No questions found!");
    return;
  }

  current = 0;
  userAnswers = Array(questions.length).fill(null);
  timePerQ = Array(questions.length).fill(0);

  document.getElementById("resultArea").classList.add("hidden");
  quizArea.classList.remove("hidden");

  loadQuestion();
  startTimer();
};

// ====== LOAD QUESTION ======
function loadQuestion() {
  const q = questions[current];

  qIndex.innerText = `Question ${current + 1} of ${questions.length}`;
  questionText.innerText = q.q;

  optionsList.innerHTML = "";

  q.options.forEach((opt, i) => {
    const li = document.createElement("li");
    li.innerText = opt;

    if (userAnswers[current] === i) {
      li.classList.add("selected");
    }

    li.onclick = () => {
      userAnswers[current] = i;
      loadQuestion(); // refresh
    };

    optionsList.appendChild(li);
  });
}

// ====== TIMER ======
function startTimer() {
  timeLeft = 20;
  timeRemaining.innerText = timeLeft;

  timer = setInterval(() => {
    timeLeft--;
    timeRemaining.innerText = timeLeft;

    if (timeLeft <= 0) {
      clearInterval(timer);
      nextQuestion();
    }
  }, 1000);
}

function nextQuestion() {
  timePerQ[current] = 20 - timeLeft;

  if (current < questions.length - 1) {
    current++;
    loadQuestion();
    startTimer();
  } else {
    finishQuiz();
  }
}

// ====== BUTTON HANDLERS ======
nextBtn.onclick = nextQuestion;

prevBtn.onclick = () => {
  if (current > 0) {
    current--;
    loadQuestion();
  }
};

submitBtn.onclick = finishQuiz;

// ====== FINISH QUIZ ======
function finishQuiz() {
  clearInterval(timer);
  quizArea.classList.add("hidden");
  resultArea.classList.remove("hidden");

  let correct = 0;
  questions.forEach((q, i) => {
    if (userAnswers[i] === q.answer) correct++;
  });

  const wrong = questions.length - correct;
  const score = Math.round((correct / questions.length) * 100);

  totalQ.innerText = questions.length;
  correctCount.innerText = correct;
  incorrectCount.innerText = wrong;
  scorePercent.innerText = score;

  correctPercentText.innerText = score + "%";
  wrongPercentText.innerText = 100 - score + "%";

  renderTimeChart();
}

// ====== CHART ======
function renderTimeChart() {
  if (timeChart) timeChart.destroy();

  const ctx = document.getElementById("timeChart");

  timeChart = new Chart(ctx, {
    type: "line",
    data: {
      labels: questions.map((_, i) => "Q" + (i + 1)),
      datasets: [
        {
          label: "Time Taken (seconds)",
          data: timePerQ,
          borderWidth: 2
        }
      ]
    }
  });
}

// ====== RETRY ======
document.getElementById("retryBtn").onclick = () => {
  resultArea.classList.add("hidden");
};

