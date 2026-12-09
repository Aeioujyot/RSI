# Preview: Sinai_build_clean_dataset.ipynb

_Build clean dataset. 20 cells. This is a read-only preview of the notebook, code and text, no outputs._


---


# Build the clean dataset

Makes one clean table, one row per ED visit, with the features and the label, ready for modeling. Saves it as a CSV so the other notebooks just load that instead of touching the 7M-row file again.

Features: utilization history, visit info, diagnosis group (dummies), and SDOH screening behavior (whether the patient was screened before this visit). No demographics, we don't have them.


## Setup


**Cell 2 (code):**

```python
from google.colab import drive
drive.mount('/content/drive')

import pandas as pd
import numpy as np
import zipfile

BASE = "/content/drive/MyDrive/Sinai_Research/Data/"
```


## 1. Load the ED visits

One row per ED visit. Pulling only the columns I need. Keys forced to int so the joins later don't break.


**Cell 4 (code):**

```python
need = ['EncounterKey','PatientDurableKey','AdmissionInstant','Date','IsEdVisit',
        'IsInpatientAdmission','IsObservation','AdmissionType','PrimaryDiagnosisKey']

parts = []
with zipfile.ZipFile(BASE + "encounters_csv.zip") as z:
    with z.open("encounters.csv") as f:
        for ch in pd.read_csv(f, usecols=need, low_memory=False, chunksize=1_000_000):
            parts.append(ch[ch['IsEdVisit'] == 1])
ed = pd.concat(parts, ignore_index=True)

ed['PatientDurableKey'] = pd.to_numeric(ed['PatientDurableKey'], errors='coerce').astype('int64')
ed['EncounterKey']      = pd.to_numeric(ed['EncounterKey'], errors='coerce').astype('int64')
print("ED visits loaded:", f"{len(ed):,}")
```


#### Count all encounters per patient in a second pass over the patient ID column.


**Cell 6 (code):**

```python
counts = {}
with zipfile.ZipFile(BASE + "encounters_csv.zip") as z:
    with z.open("encounters.csv") as f:
        for ch in pd.read_csv(f, usecols=['PatientDurableKey'], chunksize=2_000_000):
            for k, v in ch['PatientDurableKey'].value_counts().items():
                counts[k] = counts.get(k, 0) + v
visits_per_patient = pd.Series(counts)
visits_per_patient.index = visits_per_patient.index.astype('int64')
```


## 2. Label + utilization features

Sort each patient's ED visits in time, then build the 30-day return label and the history features.


**Cell 8 (code):**

```python
ed['AdmissionInstant'] = pd.to_datetime(ed['AdmissionInstant'], errors='coerce')
ed['Date']             = pd.to_datetime(ed['Date'], errors='coerce')
ed = ed.dropna(subset=['AdmissionInstant']).sort_values(['PatientDurableKey','AdmissionInstant'])

# 30-day return label
nxt = ed.groupby('PatientDurableKey')['AdmissionInstant'].shift(-1)
gap = (nxt - ed['AdmissionInstant']).dt.total_seconds() / 86400
ed['readmit_30d'] = ((gap > 0) & (gap <= 30)).astype(int)

# utilization
ed['prior_ed_visits'] = ed.groupby('PatientDurableKey').cumcount()        # 0 = first ED visit
ed['is_recurring']    = (ed['prior_ed_visits'] > 0).astype(int)
prev = ed.groupby('PatientDurableKey')['AdmissionInstant'].shift(1)
ed['days_since_last_ed'] = (ed['AdmissionInstant'] - prev).dt.total_seconds() / 86400
ed['days_since_last_ed'] = ed['days_since_last_ed'].fillna(-1)             # -1 = no prior ED visit
ed['total_visits'] = ed['PatientDurableKey'].map(visits_per_patient).astype(float)

print("readmit rate:", round(ed['readmit_30d'].mean(), 3))
```


## 3. Visit info features

Hour, weekday, month of the visit, plus the admission flags. The admission flags are already 0/1.


**Cell 10 (code):**

```python
ed['visit_hour']  = ed['AdmissionInstant'].dt.hour
ed['visit_dow']   = ed['AdmissionInstant'].dt.dayofweek
ed['visit_month'] = ed['AdmissionInstant'].dt.month
ed['IsInpatientAdmission'] = (ed['IsInpatientAdmission'] == 1).astype(int)
ed['IsObservation']        = (ed['IsObservation'] == 1).astype(int)
```


## 4. Diagnosis group (with dummies)

Join the visit's diagnosis to the ICD lookup, keep the top 10 groups, lump the rest into "Other". Then one-hot encode it.


**Cell 12 (code):**

```python
dx = pd.read_csv(BASE + "diagnosis.csv", usecols=['DiagnosisKey','GroupName'])
dx['DiagnosisKey'] = pd.to_numeric(dx['DiagnosisKey'], errors='coerce')
dx = dx.dropna(subset=['DiagnosisKey']).drop_duplicates('DiagnosisKey')
dx['DiagnosisKey'] = dx['DiagnosisKey'].astype('int64')

ed['PrimaryDiagnosisKey'] = pd.to_numeric(ed['PrimaryDiagnosisKey'], errors='coerce')
ed = ed.merge(dx, left_on='PrimaryDiagnosisKey', right_on='DiagnosisKey', how='left')

top_dx = ed['GroupName'].value_counts().head(10).index
ed['dx_group'] = np.where(ed['GroupName'].isin(top_dx), ed['GroupName'], 'Other')
ed['dx_group'] = ed['dx_group'].fillna('None')
ed['dx_group'].value_counts()
```


## 5. SDOH screening behavior (leakage-safe)

The creative feature. For each ED visit, how many times was the patient SDOH-screened *before* this visit. SDOH has no date of its own, so I date each screening by its encounter. Only screenings strictly before the visit count, so there's no leakage.

Heads up: SDOH dates only cover Oct 2024 onward, so this feature is sparse (about 8% of visits have a prior screening). That's a real limitation, not a bug.


**Cell 14 (code):**

```python
# Load encounter keys and dates for the SDOH join.
emap = []
with zipfile.ZipFile(BASE + "encounters_csv.zip") as z:
    with z.open("encounters.csv") as f:
        for ch in pd.read_csv(f, usecols=['EncounterKey','Date'], chunksize=2_000_000):
            emap.append(ch)
emap = pd.concat(emap, ignore_index=True)
emap['Date'] = pd.to_datetime(emap['Date'], errors='coerce')

# Read SDOH in chunks and join encounter dates.
sdp = []
for ch in pd.read_csv(BASE + "social_determinants.csv",
                      usecols=['EncounterKey','PatientDurableKey'], low_memory=False, chunksize=500_000):
    sdp.append(ch)
sd = pd.concat(sdp, ignore_index=True).merge(emap, on='EncounterKey', how='left').dropna(subset=['Date'])
```


**Cell 15 (code):**

```python
# count screenings strictly before each visit:
# stack visits + screenings, sort by date (visits before screenings on the same day),
# then a running count of screenings = screenings that happened before each visit.
vis = ed[['PatientDurableKey','Date','EncounterKey']].copy(); vis['is_screen'] = 0
scr = sd[['PatientDurableKey','Date']].copy();  scr['EncounterKey'] = -1; scr['is_screen'] = 1

both = pd.concat([vis, scr], ignore_index=True).sort_values(['PatientDurableKey','Date','is_screen'])
both['cum'] = both.groupby('PatientDurableKey')['is_screen'].cumsum()

vr = both[both['is_screen'] == 0][['EncounterKey','cum']].rename(columns={'cum':'n_screenings_before'})
ed = ed.merge(vr, on='EncounterKey', how='left')
ed['n_screenings_before'] = ed['n_screenings_before'].fillna(0).astype(int)
ed['screened_before']     = (ed['n_screenings_before'] > 0).astype(int)
print("screened_before rate:", round(ed['screened_before'].mean(), 3))
```


## 6. Put it together and save

One-hot the diagnosis group, pick the final columns, save the CSV. Keeping EncounterKey, PatientDurableKey, and visit_date for the time split and any later joins (drop them before modeling).


**Cell 17 (code):**

```python
ed = ed.rename(columns={'Date':'visit_date'})

dx_dummies = pd.get_dummies(ed['dx_group'], prefix='dx').astype(int)
dx_dummies.columns = [c.replace(' ','_').replace(',','').replace('/','_')[:40] for c in dx_dummies.columns]

final_cols = ['EncounterKey','PatientDurableKey','visit_date','readmit_30d',
              'prior_ed_visits','is_recurring','total_visits','days_since_last_ed',
              'visit_hour','visit_dow','visit_month','IsInpatientAdmission','IsObservation',
              'screened_before','n_screenings_before']
clean = pd.concat([ed[final_cols], dx_dummies], axis=1)

clean.to_csv(BASE + "sinai_ed_clean.csv", index=False)
print("saved:", clean.shape)
clean.head()
```


## 7. Dataset checks

Quick checks that nothing is broken before I trust this file.


**Cell 19 (code):**

```python
print("rows:", f"{len(clean):,}")
print("readmit rate:", round(clean['readmit_30d'].mean(), 3), "(expect ~0.194)")
print("missing values:", int(clean.isna().sum().sum()), "(expect 0)")
print("no leakage cols:", not any(c in clean.columns for c in ['next','gap','days_to_next']))
print("is_recurring matches prior>0:", (clean['is_recurring'] == (clean['prior_ed_visits']>0).astype(int)).all())
print("feature columns:", clean.shape[1] - 4)
```
