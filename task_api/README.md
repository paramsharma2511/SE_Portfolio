# TaskFlow API (Python)

A small FastAPI task service with validated request models, create/list/filter/read/complete/delete endpoints, and API tests.

## Run
```bash
python -m venv .venv
source .venv/bin/activate  # Windows: .venv\\Scripts\\activate
pip install -r requirements.txt
uvicorn app:app --reload
```

## Test
```bash
pytest -q
```

The current implementation stores tasks in process memory for a simple runnable demo. It is not a persistent multi-user production service; database persistence, authentication, and concurrency controls are not implemented.
