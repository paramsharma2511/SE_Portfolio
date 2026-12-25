from dataclasses import dataclass, asdict
from typing import Optional
from fastapi import FastAPI, HTTPException, Query
from pydantic import BaseModel, Field

app = FastAPI(title="TaskFlow API", version="1.0.0")

class TaskCreate(BaseModel):
    title: str = Field(min_length=1, max_length=120)
    description: str = Field(default="", max_length=1000)

class Task(TaskCreate):
    id: int
    completed: bool = False

_tasks: dict[int, Task] = {}
_next_id = 1

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/tasks", response_model=Task, status_code=201)
def create_task(payload: TaskCreate):
    global _next_id
    task = Task(id=_next_id, title=payload.title, description=payload.description)
    _tasks[_next_id] = task
    _next_id += 1
    return task

@app.get("/tasks", response_model=list[Task])
def list_tasks(completed: Optional[bool] = None, limit: int = Query(default=50, ge=1, le=100)):
    tasks = list(_tasks.values())
    if completed is not None:
        tasks = [task for task in tasks if task.completed == completed]
    return tasks[:limit]

@app.get("/tasks/{task_id}", response_model=Task)
def get_task(task_id: int):
    task = _tasks.get(task_id)
    if task is None:
        raise HTTPException(status_code=404, detail="Task not found")
    return task

@app.patch("/tasks/{task_id}/complete", response_model=Task)
def complete_task(task_id: int):
    task = _tasks.get(task_id)
    if task is None:
        raise HTTPException(status_code=404, detail="Task not found")
    updated = task.model_copy(update={"completed": True})
    _tasks[task_id] = updated
    return updated

@app.delete("/tasks/{task_id}", status_code=204)
def delete_task(task_id: int):
    if _tasks.pop(task_id, None) is None:
        raise HTTPException(status_code=404, detail="Task not found")
