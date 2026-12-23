---
name: write-tests
description: Writing new Selenium tests for saucedemo.com following our workflow. Use it when I ask for new tests for a feature.
---

# Writing new tests

Follow these steps in order. Do not skip any step.

1. **Branch:** work directly on main. Do not create branches or pull requests. Run git pull before you start.
2. **Scenarios:** read the scenarios I gave you. If any of them is unclear or illogical, ask me. Suggest scenarios that may be missing, but do not add them without my approval.
3. **Plan:** show me a plan: which page classes and methods you will add or change, which tests you will write and where you will use @DataProvider. Wait for my approval.
4. **Code:** write the tests following the rules in CLAUDE.md. Read error messages and texts from the site, do not make them up.
5. **Run:** run mvn test and show the results as a table (test → result).
6. **If a test fails:** explain whether the problem is in the test or in the application. If it is a bug in the application, do NOT change the test to make it pass. Move it to the known-bugs group and write a bug report in docs/bugs/.
7. **Review:** show me a summary of the changed files and the test results. Wait for my approval.
8. **Commit and push:** only if all tests outside the known-bugs group pass. Commit to main with a message in English, then push.
