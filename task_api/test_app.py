from fastapi.testclient import TestClient
from app import app, _tasks

client = TestClient(app)

def setup_function():
    _tasks.clear()

def test_health():
    assert client.get('/health').json() == {'status': 'ok'}

def test_create_list_and_filter():
    response = client.post('/tasks', json={'title': 'Write tests'})
    assert response.status_code == 201
    task_id = response.json()['id']
    assert client.get('/tasks').json()[0]['title'] == 'Write tests'
    assert client.get('/tasks', params={'completed': 'true'}).json() == []
    assert task_id == 1

def test_complete_and_delete():
    task_id = client.post('/tasks', json={'title': 'Ship API'}).json()['id']
    assert client.patch(f'/tasks/{task_id}/complete').json()['completed'] is True
    assert client.delete(f'/tasks/{task_id}').status_code == 204
    assert client.get(f'/tasks/{task_id}').status_code == 404

def test_validation_and_missing_task():
    assert client.post('/tasks', json={'title': ''}).status_code == 422
    assert client.get('/tasks/999').status_code == 404
