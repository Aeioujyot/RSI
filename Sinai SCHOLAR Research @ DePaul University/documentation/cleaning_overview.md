# Cleaning Files

Notebooks and documentation for preparing the modeling datasets.

---

## code/

| File | What it does |
|---|---|
| `Sinai_full_cleaning_pipeline.ipynb` | Builds the modeling datasets from the source tables. Loads encounters, merges diagnosis, builds the engineered features, makes the readmission labels, cleans all 14 SDOH features, joins the final matrix, and cuts the clean subset. Start here. |
| `Sinai_build_clean_dataset.ipynb` | Builds `sinai_ed_clean.csv` from the ED visits only. |
| `6-30_notebook.ipynb` | Exploratory analysis and missingness audit used to develop the cleaning rules. |

Run `Sinai_full_cleaning_pipeline.ipynb` to rebuild the full encounter matrix and the subset. Use the ED build notebook to regenerate `sinai_ed_clean.csv`.

---

## cleaned_data/

| File | Rows | Columns | What it is |
|---|---|---|---|
| `sinai_ed_clean.csv` | 261,288 | 26 | ED visits only, no missing values. Used for the logistic regression and the significance tests. |
| `sinai_sdoh_clean.csv` | 87,784 | 12 | The cleaned SDOH answers at encounter level, one row per encounter. |
| `exp3_optionA_subset.parquet` | 22,625 | 42 | The clean subset: encounter fields all present and at least one SDOH answer. Readmit rate 14.28%. This is what the three precision-tuned models run on. |

`sinai_final_matrix.csv.gz`, the full 7,675,801 by 37 matrix, is not in here because
it is 136 MB. The pipeline notebook rebuilds it.

---

## documentation/

| File | What it is |
|---|---|
| `sinai_final_matrix_column_reference.txt` | Every column in the final matrix with its response type and exact null count. |
| `README.md` | Setup, dependencies, and run order. |
| `sdoh_feature_slides.md` | Per-question value counts, the encoding used, why each feature was kept, and its coverage. |
| `slide_extra_questions.md` | Response counts, encoding, and coverage for the Edinburgh scale and residential moves. |
| `Sinai_build_clean_dataset_preview.md` | Markdown preview of the dataset build notebook. |

---

## audit_figures/

`chart_sdoh_coverage.png` plus the per-question value count tables as images.

---

## The cleaning rules

**Non-responses become missing.** Both `Patient declined` and `Patient unable to
answer` are treated as missing. Housing payment difficulty uses a separate
category for nonresponse.

**Response encoding.** Use the binary, ordinal, or numeric encoding specified for each item.

**Repeated answers.** For repeated coded responses within an encounter, keep the maximum value.

**Missing stays missing.** Blanks are not filled in at the cleaning stage. At
modeling time each column gets a companion flag recording whether it was observed,
so whether a patient was screened at all remains usable as a signal.

---

## SDOH audit findings

**The PHQ-2 is stored under two names.** "Patient Health Questionnaire-2 Score"
has 1,730 responses and "PHQ-2 Total Score" has 1,153. Both use the same 0 to 6
scale. Only one encounter carries both labels across 2,883 responses. The pipeline
combines them as one instrument.

**The IPV domain is misspelled.** It is stored as `violance`, so a filter on the
correct spelling returns zero of the 191,605 rows.

**Edinburgh scale coverage.** This perinatal screener appears in 0.01% of ED
visits and in the records of 2.1% of ED patients. The depression indicator
combines the Edinburgh cutoff of 13 with the PHQ-2 cutoff of 3.

**Two pairs of housing questions are near duplicates.** The main versions have
47,438 and 53,603 responses, and the alternate phrasings of the same questions have
3 and 4. Those look like an alternate system build.

---

## Additional cleaning decisions

**Diagnosis had 148,707 duplicate keys**, deduplicated before the merge. Without
that the join fans out and the encounter count grows.

**Encounter length comes out zero or negative on 0.41% of rows** and those are
nulled rather than patched, since the cause could not be determined from the
available tables.

**Housing moves had implausible values**, including one answer of 915 moves in a
year. Anything at 50 or above is dropped as a data entry error, along with the
rows coded `*Unknown`.

**Exercise volume** multiplies days per week by minutes per session and divides by
60. The top minutes bucket is recorded as "150+ min" and gets read as 150, so the
figure slightly understates volume for the most active patients.

**Abuse** combines four separate yes/no items with OR logic. Yes on any item is
positive, all-no is negative, and nothing answered is missing.

**Subset criteria.** Requiring all 14 SDOH items and three encounter fields
leaves 97 of 1,048,800 rows (0.009%). The modeling subset requires all three
encounter fields and at least one observed SDOH item.

---

## Coverage check

Compare a rebuild with these reported coverage rates using the same source
extract and cohort definitions.

| Cohort | SDOH coverage |
|---|---|
| All encounters | 1.09% |
| Hospital admissions | 27.15% |
| Inpatient admissions | 28.58% |
| ED visits | 6.60% |

---

## Reading the source files

pandas reads text columns as `string` dtype now rather than `object`. A missingness
check written against `object` finds nothing and gives no warning.

The social determinants file has to be read in chunks or the parser fails.

The encounters zip contains a hidden `__MACOSX` folder, so the member has to be
opened by name rather than by position.
