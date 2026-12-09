# SDOH Feature Slides

---

## Slide 1: Cleaning the SDOH answers

The table stores one row per question per encounter, answer as text.

- Treat `Patient declined` and `Patient unable to answer` as missing.
- Encode each response using the scale listed below.
- For repeated answers to the same question within an encounter, keep the maximum coded value.

Result: 87,766 encounters, 64,605 patients, 7 features.

Only 54% of those encounters have all seven questions.

---

## Slide 2: Transportation (2 questions)

Two items from the transportation screener.

**Q1.** *In the past 12 months, has lack of transportation kept you from medical appointments or from getting medications?* (82,166)

| answer | n | % |
|---|---|---|
| No | 75,949 | 92.4 |
| Yes | 3,525 | 4.3 |
| declined | 1,638 | 2.0 |
| unable | 1,054 | 1.3 |

**Q2.** *In the past 12 months, has lack of transportation kept you from meetings, work, or from getting things needed for daily living?* (82,107)

| answer | n | % |
|---|---|---|
| No | 76,070 | 92.6 |
| Yes | 3,281 | 4.0 |
| declined | 1,698 | 2.1 |
| unable | 1,058 | 1.3 |

No = 0, Yes = 1.

These were the best-covered items. They measure barriers to getting to appointments, obtaining medications, and managing daily needs.

**Coverage:** 6.41% of ED visits, 33.6% of ED patients.

---

## Slide 3: Social connections (3 questions)

These items track social contact, group membership, and participation.

**Q1.** *How often do you get together with friends or relatives?* (62,039)

| answer | n | % |
|---|---|---|
| >3x a week | 20,068 | 32.3 |
| Once a week | 18,706 | 30.2 |
| Twice a week | 8,689 | 14.0 |
| 3x a week | 6,137 | 9.9 |
| Never | 4,575 | 7.4 |
| declined / unable | 3,864 | 6.3 |

Never = 0 up to >3x a week = 4.

**Q2.** *Do you belong to any clubs or organizations such as church groups, unions, fraternal or athletic groups, or school groups?* (61,743)

| answer | n | % |
|---|---|---|
| No | 36,892 | 59.8 |
| Yes | 21,843 | 35.4 |
| declined / unable | 3,008 | 4.9 |

No = 0, Yes = 1.

**Q3.** *How often do you attend meetings of the clubs or organizations you belong to?* (60,772)

| answer | n | % |
|---|---|---|
| Never | 33,693 | 55.4 |
| >4x a year | 17,542 | 28.9 |
| 1-4x a year | 3,986 | 6.6 |
| declined / unable | 5,551 | 9.1 |

Never = 0, 1-4x = 1, >4x = 2.

The three items measure distinct aspects of social connection.

Attendance had the highest nonresponse (9.1%) and overlaps with group membership. Consider dropping it first.

**Coverage:** ~4.1% of ED visits, ~27% of ED patients.

---

## Slide 4: Stress

*Do you feel stress - tense, restless, nervous, or anxious, or unable to sleep at night because your mind is troubled all the time - these days?* (70,005)

| answer | n | % |
|---|---|---|
| Not at all | 24,347 | 34.8 |
| Only a little | 18,200 | 26.0 |
| To some extent | 14,073 | 20.1 |
| Rather much | 5,530 | 7.9 |
| Very much | 4,690 | 6.7 |
| declined / unable | 3,165 | 4.5 |

Not at all = 0 up to Very much = 4.

This is the only stress item. About 14.6% of responses were in the two highest categories.

**Coverage:** 3.83% of ED visits, 28.2% of ED patients.

---

## Slide 5: Exercise

*On average, how many days per week do you engage in moderate to strenuous exercise (like a brisk walk)?* (66,373)

| answer | n | % |
|---|---|---|
| 0 days | 22,860 | 34.4 |
| 1 day | 3,287 | 5.0 |
| 2 days | 6,297 | 9.5 |
| 3 days | 9,662 | 14.6 |
| 4 days | 5,241 | 7.9 |
| 5 days | 8,319 | 12.5 |
| 6 days | 2,341 | 3.5 |
| 7 days | 6,363 | 9.6 |
| declined / unable | 2,003 | 3.0 |

Keep the recorded number of exercise days, from 0 to 7.

Exercise days had the lowest nonresponse of the seven items. About one third of recorded answers were zero.

**Coverage:** 4.27% of ED visits, 28.3% of ED patients.

---

## Slide 6: SDOH coverage by visit and patient

| feature | ED visits | ED patients |
|---|---|---|
| transport (medical) | 6.41% | 33.6% |
| transport (daily) | 6.41% | 33.6% |
| exercise | 4.27% | 28.3% |
| clubs member | 4.13% | 27.1% |
| social contact | 4.13% | 26.9% |
| clubs attend | 4.11% | 26.5% |
| stress | 3.83% | 28.2% |
| **any of the 7** | **6.46%** | **35.0%** |

At least one of these seven answers was recorded for 6.46% of ED visits and for 35.0% of ED patients across encounters.

The ED return model uses prior screening history. To include individual answers, link dated responses by patient and use only responses available before the index visit.
