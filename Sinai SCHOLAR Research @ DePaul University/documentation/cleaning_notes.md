# Sinai 30-Day ED Return Project

Code for predicting 30-day emergency department return using the Sinai Epic EHR export. The pipeline profiles the data, builds a clean modeling dataset, trains and evaluates models, and renders the paper figures.

## Requirements

- Google Colab (or a local Jupyter environment).
- Python packages: pandas, numpy, scikit-learn, scipy, matplotlib. All are preinstalled in Colab.
- The five source files in a single Google Drive folder:
  - `encounters_csv.zip`
  - `social_determinants.csv`
  - `diagnosis.csv`
  - `departments.csv`
  - `tigercensuscodes.csv`

## Setup

Each notebook mounts Google Drive and reads from one folder. Set the `BASE` variable at the top of every notebook to that folder path, keeping the trailing slash:

```python
BASE = "/content/drive/MyDrive/Sinai_Research/Data/"
```

## Run order

Build the ED dataset before running the model, paper figures, or matrix sections of the EDA notebook. The initial data checks can run directly from the source tables.

1. **`6-30_notebook.ipynb`** — Exploratory data analysis. Profiles the five files, reports missingness, cleans values, defines one row per ED visit, and includes the correlation, confusion, and association matrices. The matrix section uses `sinai_ed_clean.csv`.

2. **`Sinai_build_clean_dataset.ipynb`** — Builds the modeling dataset. Produces `sinai_ed_clean.csv` (one row per ED visit, with the label and features). Run this before modeling or figures.

3. **`Sinai_modeling.ipynb`** — Loads `sinai_ed_clean.csv`, applies a time-based train/test split, runs the feature-block ablation, and compares logistic regression with gradient boosting.

4. **`Sinai_paper_figures.ipynb`** — Renders every paper figure and saves each as PNG and PDF to a `figures/` folder in the Drive directory.

## Output files

- `sinai_ed_clean.csv` — the clean modeling dataset (261,288 rows, one per ED visit). Produced by notebook 2; consumed by notebooks 3 and 4.
- `figures/` — figures written by notebook 4.

## Notes

- Notebooks 3 and 4 require `sinai_ed_clean.csv` to exist in `BASE`. Run notebook 2 first, or place the file there.
- The `social_determinants.csv` file is read in chunks because a single-shot read fails on this file. The encounters file is read from the zip by member name. Both are handled in the code.
- Patient and encounter keys are cast to integers before any join. Use consistent key types across tables before joining.
- No patient demographics table is present in the source data. Demographic subgroup analysis requires a linked demographics table.

## Key results

- 30-day ED return rate: 0.194.
- Logistic regression, all features: AUROC 0.709, AUPRC 0.435.
- Gradient boosting, all features: AUROC 0.725, AUPRC 0.448.
- The ED analysis found the strongest contribution from utilization history. Diagnosis and visit features produced small AUROC gains, and screening history showed no statistically significant gain.
