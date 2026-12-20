import { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  addVehicle,
  createIntersection,
  deleteIntersection,
  getIntersectionState,
  listIntersections,
  setRoadSign,
  setTrafficLight,
  stepSimulation,
} from './api.js';
import './styles.css';

function ListIcon() {
  return <span className="list-icon" aria-hidden="true"><i /><i /><i /></span>;
}

function App() {
  const [items, setItems] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [stateText, setStateText] = useState('');
  const [events, setEvents] = useState([]);

  const [name, setName] = useState('');
  const [type, setType] = useState('REGULAR');
  const [roadCount, setRoadCount] = useState(4);
  const [lanes, setLanes] = useState(2);
  const [length, setLength] = useState(6);
  const [withLights, setWithLights] = useState(true);

  const [roadIndex, setRoadIndex] = useState(0);
  const [regMode, setRegMode] = useState('LIGHT');
  const [lightGreen, setLightGreen] = useState(true);
  const [signType, setSignType] = useState('MAIN_ROAD');

  const [vehRoadIndex, setVehRoadIndex] = useState(0);
  const [lane, setLane] = useState(0);
  const [vehType, setVehType] = useState('CAR');
  const [maneuver, setManeuver] = useState('STRAIGHT');

  const [attempt, setAttempt] = useState(0);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(false);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState('');

  useEffect(() => {
    const controller = new AbortController();
    listIntersections(controller.signal)
      .then((data) => {
        setItems(data);
        if (data.length > 0 && !selectedId) {
          setSelectedId(data[0].id);
        }
      })
      .catch(() => {
        if (!controller.signal.aborted) {
          setLoadError(true);
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      });

    return () => controller.abort();
  }, [attempt]);

  useEffect(() => {
    if (!selectedId) {
      setStateText('');
      return;
    }
    const controller = new AbortController();
    getIntersectionState(selectedId, controller.signal)
      .then((text) => setStateText(text || ''))
      .catch(() => {});
    return () => controller.abort();
  }, [selectedId]);

  const unavailable = loading || loadError || saving;
  const selected = items.find((item) => item.id === selectedId) || null;

  function retry() {
    setLoadError(false);
    setLoading(true);
    setAttempt((previous) => previous + 1);
  }

  async function save(action, errorMessage) {
    setSaving(true);
    setMessage('');
    try {
      await action();
    } catch {
      setMessage(errorMessage);
    } finally {
      setSaving(false);
    }
  }

  function handleCreate(event) {
    event.preventDefault();
    const trimmed = name.trim();
    if (unavailable || !trimmed) return;

    save(async () => {
      const created = await createIntersection({
        name: trimmed,
        type,
        roadCount: Number(roadCount),
        lanes: Number(lanes),
        length: Number(length),
        withLights,
      });
      setItems((previous) => [created, ...previous]);
      setSelectedId(created.id);
      setEvents([]);
      setName('');
    }, 'Не удалось создать перекрёсток. Проверьте параметры.');
  }

  function handleRemove(id) {
    if (unavailable) return;

    save(async () => {
      await deleteIntersection(id);
      setItems((previous) => previous.filter((item) => item.id !== id));
      if (selectedId === id) {
        setSelectedId(null);
        setStateText('');
        setEvents([]);
      }
    }, 'Не удалось удалить перекрёсток. Попробуйте ещё раз.');
  }

  function handleRegulation(event) {
    event.preventDefault();
    if (!selected || unavailable) return;

    save(async () => {
      if (regMode === 'LIGHT') {
        await setTrafficLight(selected.id, Number(roadIndex), lightGreen);
      } else {
        await setRoadSign(selected.id, Number(roadIndex), signType);
      }
      setStateText((await getIntersectionState(selected.id)) || '');
    }, 'Не удалось сохранить настройку дороги.');
  }

  function handleAddVehicle(event) {
    event.preventDefault();
    if (!selected || unavailable) return;

    save(async () => {
      const vehicle = await addVehicle(selected.id, {
        roadIndex: Number(vehRoadIndex),
        lane: Number(lane),
        type: vehType,
        maneuver,
      });
      setEvents([`Добавлен: ${vehicle.label}`]);
      setStateText((await getIntersectionState(selected.id)) || '');
    }, 'Не удалось добавить автомобиль.');
  }

  function handleStep() {
    if (!selected || unavailable) return;

    save(async () => {
      const result = await stepSimulation(selected.id);
      setEvents(result.events || []);
      setStateText(result.state || '');
    }, 'Не удалось выполнить шаг моделирования.');
  }

  return (
    <>
      <header className="app-header">
        <div className="frame brand"><ListIcon /> Перекрёстки</div>
      </header>

      <main className="frame workspace">
        <h1>Моделирование перекрёстков</h1>

        <form className="panel" onSubmit={handleCreate}>
          <h2>Создать перекрёсток</h2>
          <div className="grid-form">
            <input
              placeholder="Название перекрёстка"
              value={name}
              onChange={(event) => setName(event.target.value)}
              disabled={unavailable}
              required
            />
            <select value={type} onChange={(event) => setType(event.target.value)} disabled={unavailable}>
              <option value="REGULAR">Обычный</option>
              <option value="ROUNDABOUT">Круговой</option>
            </select>
            <input
              type="number"
              min="3"
              max="6"
              value={roadCount}
              onChange={(event) => setRoadCount(event.target.value)}
              disabled={unavailable}
              aria-label="Количество дорог"
            />
            <input
              type="number"
              min="1"
              max="4"
              value={lanes}
              onChange={(event) => setLanes(event.target.value)}
              disabled={unavailable}
              aria-label="Количество полос"
            />
            <input
              type="number"
              min="4"
              value={length}
              onChange={(event) => setLength(event.target.value)}
              disabled={unavailable}
              aria-label="Длина дороги"
            />
            <select
              value={withLights ? 'true' : 'false'}
              onChange={(event) => setWithLights(event.target.value === 'true')}
              disabled={unavailable}
            >
              <option value="true">Светофоры</option>
              <option value="false">Знаки</option>
            </select>
          </div>
          <button className="primary" type="submit" disabled={unavailable || !name.trim()}>
            + Создать
          </button>
        </form>

        {message && <p className="error" role="alert">{message}</p>}

        <section className="tasks" aria-labelledby="list-heading">
          <div className="section-heading">
            <h2 id="list-heading">Все перекрёстки</h2>
            {!loading && !loadError && <span className="count">{items.length}</span>}
          </div>

          {loading && <p className="notice" role="status">Загружаем перекрёстки…</p>}
          {loadError && (
            <div className="notice">
              <p className="error" role="alert">Не удалось загрузить данные. Проверьте, запущен ли Spring Boot.</p>
              <button type="button" onClick={retry}>Повторить</button>
            </div>
          )}
          {!loading && !loadError && items.length === 0 && (
            <div className="notice empty-state">
              <ListIcon />
              <p>Перекрёстков пока нет</p>
            </div>
          )}

          {items.length > 0 && (
            <ul className="task-list">
              {items.map((item) => (
                <li key={item.id} className="task">
                  <span className="task-title">
                    {item.name} — {item.type}
                  </span>
                  <div className="actions">
                    <button
                      type="button"
                      className={selectedId === item.id ? 'primary' : ''}
                      onClick={() => {
                        setSelectedId(item.id);
                        setEvents([]);
                      }}
                      disabled={unavailable}
                    >
                      Выбрать
                    </button>
                    <button
                      className="danger"
                      type="button"
                      onClick={() => handleRemove(item.id)}
                      disabled={unavailable}
                    >
                      Удалить
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>

        {selected && (
          <section className="panel">
            <div className="section-heading">
              <h2>Управление: {selected.name}</h2>
              <button className="primary" type="button" onClick={handleStep} disabled={unavailable}>
                Шаг моделирования
              </button>
            </div>

            <form className="inline-form" onSubmit={handleRegulation}>
              <input
                type="number"
                min="1"
                max={selected.roads.length}
                value={roadIndex + 1}
                onChange={(event) => setRoadIndex(Math.max(0, Number(event.target.value) - 1))}
                disabled={unavailable}
                aria-label="Номер дороги"
              />
              <select value={regMode} onChange={(event) => setRegMode(event.target.value)} disabled={unavailable}>
                <option value="LIGHT">Светофор</option>
                <option value="SIGN">Знак</option>
              </select>
              {regMode === 'LIGHT' ? (
                <select
                  value={lightGreen ? 'true' : 'false'}
                  onChange={(event) => setLightGreen(event.target.value === 'true')}
                  disabled={unavailable}
                >
                  <option value="true">Зелёный</option>
                  <option value="false">Красный</option>
                </select>
              ) : (
                <select value={signType} onChange={(event) => setSignType(event.target.value)} disabled={unavailable}>
                  <option value="MAIN_ROAD">Главная</option>
                  <option value="YIELD">Уступи дорогу</option>
                  <option value="STOP">Стоп</option>
                </select>
              )}
              <button type="submit" disabled={unavailable}>Сохранить</button>
            </form>

            <form className="inline-form" onSubmit={handleAddVehicle}>
              <input
                type="number"
                min="1"
                max={selected.roads.length}
                value={vehRoadIndex + 1}
                onChange={(event) => setVehRoadIndex(Math.max(0, Number(event.target.value) - 1))}
                disabled={unavailable}
                aria-label="Дорога для автомобиля"
              />
              <input
                type="number"
                min="1"
                max={selected.roads[0]?.lanes || 1}
                value={lane + 1}
                onChange={(event) => setLane(Math.max(0, Number(event.target.value) - 1))}
                disabled={unavailable}
                aria-label="Полоса"
              />
              <select value={vehType} onChange={(event) => setVehType(event.target.value)} disabled={unavailable}>
                <option value="CAR">Легковой</option>
                <option value="TRUCK">Грузовик</option>
                <option value="ROAD_TRAIN">Автопоезд</option>
              </select>
              <select value={maneuver} onChange={(event) => setManeuver(event.target.value)} disabled={unavailable}>
                <option value="STRAIGHT">Прямо</option>
                <option value="LANE_CHANGE">Перестроение</option>
                <option value="TURN_RIGHT">Направо</option>
                <option value="TURN_LEFT">Налево</option>
                <option value="U_TURN">Разворот</option>
              </select>
              <button type="submit" disabled={unavailable}>Добавить авто</button>
            </form>

            {stateText && <pre className="state-box">{stateText}</pre>}
            {events.length > 0 && (
              <ul className="events-list">
                {events.map((eventText, idx) => (
                  <li key={idx}>{eventText}</li>
                ))}
              </ul>
            )}
          </section>
        )}
      </main>
    </>
  );
}

createRoot(document.getElementById('root')).render(<App />);