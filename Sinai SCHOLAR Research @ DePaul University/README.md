# Sinai Scholar Research — DePaul University

Predicting emergency-department recurrence from social determinants of health (SDOH), using de-identified encounter data from Sinai. The work runs from raw hospital tables through cleaning, exploratory analysis, modeling, and the figures used in the writeup.

## Structure

```
notebooks/        Analysis in run order, 01 → 12
data/             Datasets (withheld — see data/README.md)
figures/          Generated figures
  paper/          Final paper figures (Figure1–7, supplementary)
  models/         ROC / PR / confusion-matrix / feature-importance plots
  data_recap/     Cohort and feature-matrix overview charts
  sdoh_tables/    Per-question SDOH value-count tables
documentation/    Cleaning notes, column reference, SDOH feature writeups
```

## Notebooks

| # | Notebook | Purpose |
|---|---|---|
| 01 | `01_eda_missingness_audit.ipynb` | Exploratory analysis and the missingness audit the cleaning rules came out of |
| 02 | `02_eda.ipynb` | Main exploratory data analysis |
| 03 | `03_eda_starter.ipynb` | Earlier EDA scratch work |
| 04 | `04_build_clean_dataset.ipynb` | Narrow build of `sinai_ed_clean.csv` from ED visits |
| 05 | `05_cleaning_pipeline.ipynb` | Full pipeline: raw tables in, cleaned datasets out |
| 06 | `06_modeling.ipynb` | Modeling setup and experiment framing |
| 07 | `07_logistic_regression.ipynb` | Logistic regression baseline |
| 08 | `08_random_forest.ipynb` | Random forest model |
| 09 | `09_random_forest_full.ipynb` | Random forest on the full feature matrix |
| 10 | `10_xgboost.ipynb` | XGBoost model |
| 11 | `11_significance_tests.ipynb` | Statistical significance tests |
| 12 | `12_paper_figures.ipynb` | Figures for the paper |

## Data

The hospital datasets are **not included** — access is restricted and I do not have permission to publicize them. See `data/README.md`. The notebooks expect the data files to be placed in `data/` locally. `documentation/cleaning_overview.md` describes exactly how the cleaned datasets are built.
