package com.verity.verity.repositories;

import com.verity.verity.models.MediaLesson;
import com.verity.verity.models.QuizQuestion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LearningRepository {

    public List<MediaLesson> getLessons() {
        List<MediaLesson> lessons = new ArrayList<>();

        lessons.add(new MediaLesson(
                "L1",
                "Lateral Reading & Source Evaluation",
                "How to verify unfamiliar publishers by opening extra tabs instead of reading down.",
                "4 min read",
                "Source Analysis",
                "Lateral reading is the practice of leaving a website you are evaluating to search for what OTHER trusted independent sources say about that site. Professional fact-checkers do not spend time analyzing the design or 'About' page of an unknown site—they open new browser tabs immediately to cross-reference domain reputation, funding sources, and editorial standards.",
                Arrays.asList(
                        "Leave the target website immediately to research its background.",
                        "Check Wikipedia, IFCN fact-checkers, and media bias databases.",
                        "Look for ownership disclosures and transparent correction policies."
                )
        ));

        lessons.add(new MediaLesson(
                "L2",
                "Detecting Manipulated Screenshots & Images",
                "Spotting fake tweets, altered headlines, and out-of-context photos.",
                "5 min read",
                "Visual Literacy",
                "Manipulated images and fabricated screenshot tweets are among the fastest spreading forms of online misinformation. Inspect image text alignment, font rendering inconsistencies, and missing timestamps. Use reverse image search tools (Google Lens, TinEye) to trace original photo publication dates and original context.",
                Arrays.asList(
                        "Use reverse image search to trace the earliest publication date.",
                        "Look for mismatched fonts or blur artifacts around text in screenshots.",
                        "Beware of genuine photos attached to fabricated, emotionally charged captions."
                )
        ));

        lessons.add(new MediaLesson(
                "L3",
                "Recognizing Emotional Triggers & Outrage Bait",
                "Why high-emotion content is engineered to bypass critical thinking.",
                "3 min read",
                "Psychology of Misinfo",
                "Content engineered to trigger strong emotional responses—such as anger, fear, or moral outrage—is shared significantly faster than neutral informational posts. Before hitting 'share', pause and assess whether the post is designed to manipulate your feelings rather than inform you with verifiable facts.",
                Arrays.asList(
                        "Pause when feeling an intense urge to share an shocking headline immediately.",
                        "Check if the article uses sensationalist loaded language instead of neutral evidence.",
                        "Search for calm, primary source documentation before reacting."
                )
        ));

        lessons.add(new MediaLesson(
                "L4",
                "Understanding Correlation vs. Causation",
                "Avoiding false conclusions from statistical graphs and studies.",
                "4 min read",
                "Data Literacy",
                "Just because two trends happen at the same time does not mean one caused the other. Spurious correlations occur frequently in viral health and economic claims. Always check whether controlled scientific trials or peer-reviewed studies establish a true causal mechanism.",
                Arrays.asList(
                        "Correlation means two things happen together; causation requires direct proof.",
                        "Look for sample size, control groups, and peer review status in study claims.",
                        "Beware of cherry-picked timeframes in viral charts."
                )
        ));

        return lessons;
    }

    public List<QuizQuestion> getQuizQuestions() {
        List<QuizQuestion> questions = new ArrayList<>();

        questions.add(new QuizQuestion(
                "Q1",
                "What is 'Lateral Reading' in media literacy?",
                Arrays.asList(
                        "Reading an entire article from start to finish before forming an opinion",
                        "Opening new browser tabs to research what independent sources say about a site",
                        "Translating an article into multiple languages to check accuracy",
                        "Skimming the headlines of several articles on the same homepage"
                ),
                1,
                "Lateral reading means leaving the original website to cross-reference publisher credibility on independent reference sites.",
                "Source Analysis"
        ));

        questions.add(new QuizQuestion(
                "Q2",
                "You see a screenshot of a breaking news tweet from a major official. What is the most reliable first step?",
                Arrays.asList(
                        "Retweet it immediately to alert your followers",
                        "Assume it is authentic if it has a high-resolution logo",
                        "Check the official account directly or look up the quote on trusted news archives",
                        "Comment asking if anyone knows if it's real"
                ),
                2,
                "Screenshots of tweets can be easily fabricated with inspect element tools. Always check the live profile or news archives.",
                "Visual Literacy"
        ));

        questions.add(new QuizQuestion(
                "Q3",
                "Which type of content is statistically shared fastest on social media platforms?",
                Arrays.asList(
                        "Nuanced academic papers with statistical data",
                        "Emotionally charged posts triggering anger or outrage",
                        "Long-form documentary transcripts",
                        "Neutral weather reports"
                ),
                1,
                "Posts that evoke strong moral outrage or fear bypass cognitive filters and receive higher viral engagement.",
                "Psychology of Misinfo"
        ));

        questions.add(new QuizQuestion(
                "Q4",
                "If Study A shows that ice cream sales and shark attacks both rise in July, what does this indicate?",
                Arrays.asList(
                        "Eating ice cream attracts sharks",
                        "Shark attacks cause people to buy ice cream",
                        "Correlation does not equal causation; both increase due to summer weather",
                        "The data is fabricated"
                ),
                2,
                "Both variables correlate with a third underlying factor (summer temperature and swimming), demonstrating correlation vs. causation.",
                "Data Literacy"
        ));

        questions.add(new QuizQuestion(
                "Q5",
                "In VERITY, what does an 'UNVERIFIED / Insufficient Evidence' verdict mean?",
                Arrays.asList(
                        "The claim has been proven false",
                        "The claim has been proven true",
                        "Available evidence is insufficient to reach a decisive conclusion",
                        "The app has an internal server error"
                ),
                2,
                "UNVERIFIED means responsible fact-checkers do not have enough traceable evidence to declare a claim true or false yet.",
                "VERITY Engine"
        ));

        return questions;
    }
}
