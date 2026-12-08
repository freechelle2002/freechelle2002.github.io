# Michelle Thompson – Computer Science ePortfolio

[Home](./) | [Enhancement One](enhancement-one.md) | [Enhancement Two](enhancement-two.md) | [Enhancement Three](enhancement-three.md) | [Code](code.md)

Welcome to my ePortfolio for CS 499, the Computer Science Capstone at Southern New Hampshire University. My artifact is **MichelleKDPTracker**, an Android inventory app (Java, XML, SQLite) I built in CS-360 and enhanced in three categories: Software Design and Engineering, Algorithms and Data Structures, and Databases.

**Quick links:** [Professional Self-Assessment](#professional-self-assessment) · [Code Review Video](#code-review) · [Enhancements](#enhancements) · [Original and Enhanced Code](code.md)

## Professional Self-Assessment

I came to computer science after many years of working with people. I spent more than 25 years in retail, including leadership roles where I trained staff, wrote training manuals, managed budgets, and built teams from the ground up. After that, I moved into health insurance, where I worked as a licensed agent, in underwriting, in a tech support role, and now as a Medicare agent. In every one of those jobs, I handled private customer information, and in health insurance I completed HIPAA training several times a year. That experience is a big reason I chose to study computer science at Southern New Hampshire University. I saw how much people trust companies with their information, and I want to be one of the people who keeps that information safe.

Completing the Computer Science program and building this ePortfolio helped me see my strengths more clearly. I am strong at breaking a big problem into small steps, explaining technical ideas in plain language, and thinking about how a system could be misused. My goal after graduation is to work in cybersecurity, especially protecting healthcare and health insurance data. To prepare, I also completed Google Cybersecurity certificate courses on Coursera, including Foundations of Cybersecurity, Play It Safe: Manage Security Risks, and Put It to Work: Prepare for Cybersecurity Jobs. This ePortfolio shows the skills I built along the way, from writing and testing code to designing databases with security in mind, and together my work shows all five Computer Science program outcomes: working with teams, communicating clearly, designing efficient solutions, using industry tools, and thinking with a security mindset.

### Collaborating in a Team Environment

Throughout the program, I learned that good software is rarely built alone. In CS 499, I recorded a code review of my own app, walking through the code the way I would for a team or a manager, pointing out weaknesses, and explaining my plan to fix them. In my courses, I regularly reviewed classmates' work in discussion posts and suggested other ways to solve a problem. I also used Git and GitHub to manage my projects with branches and commits, which is how real development teams track changes. Outside of school, I have used Jira for two to three years to track work, and in my retail leadership roles I built and trained teams, so I understand how clear communication and shared goals keep a team moving.

### Communicating with Stakeholders

My work in health insurance taught me how to explain complicated information to people who are not experts. As a Medicare agent, I explain plan details to clients every day in a way they can understand and use to make decisions. I brought that same skill into my coursework. In CS 499, I wrote narratives for each enhancement that explain not only what I changed, but why it matters, and I built this GitHub Pages site so that someone without a technical background can follow my work. In CS 370, I wrote a design defense for an AI agent that explained my choices in plain language. I have learned to change how I explain things depending on whether I am talking to a developer, a manager, or a customer.

### Data Structures and Algorithms

I learned that choosing the right data structure can make a program much faster as it grows. In my Enhancement Two, I added a HashMap so inventory search runs in O(1) average time instead of O(n), used Java's built-in sort in O(n log n) time, and used a PriorityQueue to show the items lowest in stock first. I did not just trust the Big O math. I wrote a benchmark that searched an inventory of 100,000 items 1,000 times, and the old one-by-one search took over 10 seconds while the HashMap search took 2 milliseconds. In CS 370, I trained a deep Q-learning agent to find treasure in a maze, and it reached a 100 percent win rate after I tuned and tested the training loop. These projects taught me to think about Big O and trade-offs, like using extra memory to get faster results.

### Software Engineering and Databases

I have built software in several languages and environments. In IT 312, I built a dice game in C++ with multiple classes that reads its rules from a text file, and I wrote pseudocode before coding to plan the logic. In CS 360, I built the Android app in Java that became the artifact for this ePortfolio, and in CS 465, I worked with the MEAN stack (MongoDB, Express, Angular, and Node.js) to build a full stack web application. For databases, I worked with both SQL and NoSQL. In my Enhancement Three, I improved my app's SQLite database by linking each item to the user who owns it, adding rules that block bad data, adding error handling, and writing an upgrade that moves existing data instead of deleting it. I also learned to test like a professional. For my final ePortfolio, I wrote 31 automated tests with JUnit and Robolectric, and all of them pass. When the Android emulator kept freezing, I moved my database tests to Robolectric so they could run right on my computer, which taught me patience, good troubleshooting habits, and how to choose the right tool for the job.

### Security

Security is the area I care about most. In CYB 200, I studied the CIA triad (confidentiality, integrity, and availability), mapped NIST security controls, and built a role-based access control matrix, which showed me how to limit who can see and change data. I used those ideas in my capstone. In Enhancement One, I added input validation so bad input cannot crash the app or reach the database. In Enhancement Three, I replaced plain-text passwords with salted PBKDF2 hashes (10,000 rounds) and made every database call check the logged-in user, so one user cannot see or change another user's data. Then I wrote tests that act like an attacker, such as a second user typing in another user's item ID to change or delete it, and proved those attempts are blocked. These are the same ideas used to protect patient records under HIPAA, and they connect directly to the work I want to do.

### How My Artifacts Fit Together

My ePortfolio is built around one artifact, MichelleKDPTracker, an Android inventory app I first built in CS 360. Using one app for all three categories lets you see how it grew. It starts with my code review video, where I walk through the original app and plan my changes. Enhancement One, Software Design and Engineering, made the app more reliable and easier to use with input validation, a tappable RecyclerView list, and low-stock text alerts that are only sent once. Enhancement Two, Algorithms and Data Structures, added fast search, sorting, and a low-stock priority list, backed up by a benchmark. Enhancement Three, Databases, made the app secure with hashed passwords and user-specific data. Each enhancement page includes the narrative, screenshots, and links to the original and enhanced code, and all three are backed by 31 passing automated tests. Together, they show how a basic class project became a safer, faster, and more professional app, and they show the skills I will bring to a career in cybersecurity.

## Code Review

In this video, I walk through the original app, review its strengths and weaknesses using a code review checklist, and explain my planned enhancements for all three categories.

[Watch my code review video](https://onedrive.live.com/?photosData=%2Fshare%2FB39DDA3708EDB066%21s4389532fce2a4a2db3716a14d0fe7e16%3Fithint%3Dvideo%26e%3DxDdrxL%26migratedtospo%3Dtrue&cid=B39DDA3708EDB066&redeem=aHR0cHM6Ly8xZHJ2Lm1zL3YvYy9iMzlkZGEzNzA4ZWRiMDY2L0lRQXZVNGxES3M0dFNyTnhhaFRRX240V0FiQzJZWGR0dGk4RHpzbFV1eTA5aURjP2U9eERkcnhM&view=8)

## Enhancements

Each page includes the narrative, screenshots, how I used my instructor's feedback, test results, and links to the code.

- [Enhancement One: Software Design and Engineering](enhancement-one.md): input validation, a tappable RecyclerView list, and low-stock text alerts that are only sent once
- [Enhancement Two: Algorithms and Data Structures](enhancement-two.md): HashMap search, sorting, a PriorityQueue low-stock list, and a benchmark
- [Enhancement Three: Databases](enhancement-three.md): hashed and salted passwords, user-specific data, table rules, a safe upgrade, and database tests

## Original and Enhanced Code

- [View the original and enhanced code side by side](code.md)
- [Download the original project (zip)](MichelleKDPTracker_Original.zip)
- [Download the enhanced project (zip)](MichelleKDPTracker_Enhanced.zip)

## Documents (Word)

- [Professional Self-Assessment](documents/CS499_Self_Assessment_Thompson.docx)
- [Narrative: Enhancement One](documents/CS499_Final_Narrative1_Thompson.docx)
- [Narrative: Enhancement Two](documents/CS499_Final_Narrative2_Thompson.docx)
- [Narrative: Enhancement Three](documents/CS499_Final_Narrative3_Thompson.docx)

## Certificates

- Foundations of Cybersecurity, Google, Coursera (2024): [verify](https://coursera.org/verify/3WCESCXNJB2L)
- Play It Safe: Manage Security Risks, Google, Coursera (2024): [verify](https://coursera.org/verify/BJMFDMM1YL0N)
- Put It to Work: Prepare for Cybersecurity Jobs, Google, Coursera (2024): [verify](https://coursera.org/verify/D75CCD65AR72)

**AI Acknowledgment:** I used Claude (Anthropic) to help me organize my ideas, walk me through code changes that I added and tested myself, and word the pages in this ePortfolio. The experiences and examples are my own.
