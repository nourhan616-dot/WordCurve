package com.example.wordcurve.data

private fun w(term: String, phonetic: String, meaning: String, example: String) =
    Word(term = term, phonetic = phonetic, meaning = meaning, example = example)

/** 首次启动时载入的示例词库（四级高频词）。 */
val SAMPLE_WORDS: List<Word> = listOf(
    w("abandon", "/əˈbændən/", "v. 放弃；遗弃", "He abandoned his plan to study abroad."),
    w("ability", "/əˈbɪləti/", "n. 能力；才能", "She has the ability to learn quickly."),
    w("absorb", "/əbˈzɔːb/", "v. 吸收；吸引", "Plants absorb water through their roots."),
    w("accomplish", "/əˈkʌmplɪʃ/", "v. 完成；实现", "We accomplished the task ahead of time."),
    w("accurate", "/ˈækjərət/", "adj. 准确的", "The report must be accurate."),
    w("achieve", "/əˈtʃiːv/", "v. 达到；取得", "She achieved her goal at last."),
    w("adapt", "/əˈdæpt/", "v. 适应；改编", "Animals adapt to their environment."),
    w("adequate", "/ˈædɪkwət/", "adj. 足够的；适当的", "The room is adequate for six people."),
    w("advantage", "/ədˈvɑːntɪdʒ/", "n. 优势；有利条件", "Speed is his biggest advantage."),
    w("alternative", "/ɔːlˈtɜːnətɪv/", "n. 选择；adj. 可供替代的", "There is no alternative to this plan."),
    w("analyze", "/ˈænəlaɪz/", "v. 分析", "Scientists analyze the data carefully."),
    w("appreciate", "/əˈpriːʃieɪt/", "v. 欣赏；感激", "I appreciate your help."),
    w("approach", "/əˈprəʊtʃ/", "n. 方法；v. 接近", "We need a new approach to this problem."),
    w("benefit", "/ˈbenɪfɪt/", "n. 利益；v. 有益于", "Exercise has many health benefits."),
    w("challenge", "/ˈtʃælɪndʒ/", "n. 挑战；v. 质疑", "Learning a language is a big challenge."),
    w("concentrate", "/ˈkɒnsntreɪt/", "v. 集中；专心", "Please concentrate on your work."),
    w("consequence", "/ˈkɒnsɪkwəns/", "n. 后果；结果", "Think about the consequences first."),
    w("contribute", "/kənˈtrɪbjuːt/", "v. 贡献；捐献", "Everyone should contribute to society."),
    w("efficient", "/ɪˈfɪʃnt/", "adj. 高效的", "This is an efficient way to study."),
    w("evidence", "/ˈevɪdəns/", "n. 证据", "There is no evidence for his claim."),
    w("flexible", "/ˈfleksəbl/", "adj. 灵活的", "Our schedule is flexible."),
    w("generate", "/ˈdʒenəreɪt/", "v. 产生；引起", "The project will generate new jobs."),
    w("maintain", "/meɪnˈteɪn/", "v. 维持；保养", "It is hard to maintain a good habit."),
    w("significant", "/sɪɡˈnɪfɪkənt/", "adj. 重要的；显著的", "There was a significant change."),
)
