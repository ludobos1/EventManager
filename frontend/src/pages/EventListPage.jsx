import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { format, isValid } from 'date-fns';
import './EventListPage.css';
import {useAuth} from "../AuthContext.jsx";
import {Link, useNavigate} from "react-router-dom";

const EventListPage = () => {
    const [events, setEvents] = useState([]);
    const [showForm, setShowForm] = useState(false);
    const [currentEvent, setCurrentEvent] = useState(null);
    const [loading, setLoading] = useState(true);
    const [pagination, setPagination] = useState({
        page: 0,
        size: 10,
        totalPages: 0,
        sortBy: 'time',
        type: ''
    });
    const token = localStorage.getItem('token');
    const navigate = useNavigate();
    const { user, isAuthenticated, hasRole } = useAuth();
    const username = user?.username
    const isAdmin = hasRole('ADMIN');
    const handleRegistration = async (eventToRegister) => {
        if (!isAuthenticated) {
            navigate("/login");
            return;
        }

        try {
            await axios.post('http://localhost:8080/api/registration', {
                eventId: eventToRegister.id
            }, {
                headers: {
                    Authorization: `Bearer ${localStorage.getItem('token')}`
                }
            });
            alert("Zapisano pomyślnie!");
            navigate("/myRegistrations");
        } catch (error) {
            console.error("Błąd zapisu:", error);
            alert("Nie udało się zapisać na wydarzenie.");
        }
    };

    const formatEventTime = (timeString) => {
        try {
            if (!timeString) return '— brak daty —';

            const date = typeof timeString === 'string' ? new Date(timeString) : timeString;

            if (!isValid(date)) {
                console.warn('Invalid date:', timeString);
                return '— nieprawidłowa data —';
            }

            return format(date, 'MMMM d, yyyy - HH:mm');
        } catch (error) {
            console.error('Date formatting error:', error);
            return '— błąd daty —';
        }
    };

    const fetchEvents = async () => {
        try {
            setLoading(true);
            const params = {
                page: pagination.page,
                size: pagination.size,
                sortBy: pagination.sortBy,
                type: pagination.type || undefined
            };
            let response;
            if(isAuthenticated) {
                response = await axios.get('http://localhost:8080/api/event', {
                    params,
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                });
            } else {
                response = await axios.get('http://localhost:8080/api/event', { params });
            }
            setEvents(response.data.content);
            setPagination(prev => ({
                ...prev,
                totalPages: response.data.totalPages
            }));
        } catch (error) {
            console.error('Error fetching events:', error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchEvents();
    }, [pagination.page, pagination.size, pagination.sortBy, pagination.type]);

    const handleFormSubmit = async (e) => {
        e.preventDefault();

        try {
            if (currentEvent?.id) {
                await axios.put(`http://localhost:8080/api/event/${currentEvent.id}`, currentEvent,
                {
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                });
            } else {
                await axios.post('http://localhost:8080/api/event', currentEvent,
                    {
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    });
            }

            await fetchEvents();
            setShowForm(false);
            setCurrentEvent(null);
        } catch (error) {
            console.error('Error saving event:', error);
        }
    };

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setCurrentEvent(prev => ({
            ...prev,
            [name]: name === 'time' ? format(new Date(value), 'yyyy-MM-dd HH:mm:ss') : value
        }));
    };

    const handleDelete = async (id) => {
        if (window.confirm('Are you sure you want to delete this event?')) {
            try {
                await axios.delete(`http://localhost:8080/api/event/${id}`,
                    {
                        headers: {
                            Authorization: `Bearer ${token}`
                        }
                    });
                await fetchEvents();
            } catch (error) {
                console.error('Error deleting event:', error);
            }
        }
    };

    const initNewEvent = () => {
        if (isAuthenticated) {
            setCurrentEvent({
                title: '',
                type: '',
                time: new Date().toISOString(),
                description: ''
            });
            setShowForm(true);
        } else {
            navigate("/login");
        }
    };


    return (
        <div className="event-container">
            <div className="event-header">
                <h1>Event Management</h1>
                <button
                    className="add-event-button"
                    onClick={initNewEvent}
                >
                    Add New Event
                </button>
            </div>

            {showForm && (
                <div className="event-form">
                    <h2>{currentEvent?.id ? 'Edit Event' : 'Add New Event'}</h2>
                    <form onSubmit={handleFormSubmit}>
                        <div className="form-group">
                            <label>Title</label>
                            <input
                                type="text"
                                name="title"
                                value={currentEvent?.title || ''}
                                onChange={handleInputChange}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label>Type</label>
                            <input
                                type="text"
                                name="type"
                                value={currentEvent?.type || ''}
                                onChange={handleInputChange}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label>Date & Time</label>
                            <input
                                type="datetime-local"
                                name="time"
                                value={format(new Date(currentEvent?.time || new Date()), "yyyy-MM-dd'T'HH:mm")}
                                onChange={handleInputChange}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label>Description</label>
                            <textarea
                                name="description"
                                value={currentEvent?.description || ''}
                                onChange={handleInputChange}
                                required
                            ></textarea>
                        </div>

                        <div className="form-actions">
                            <button
                                type="button"
                                className="cancel-button"
                                onClick={() => {
                                    setShowForm(false);
                                    setCurrentEvent(null);
                                }}
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                className="submit-button"
                            >
                                {currentEvent?.id ? 'Update Event' : 'Create Event'}
                            </button>
                        </div>
                    </form>
                </div>
            )}

            {loading ? (
                <p className="loading-message">Loading events...</p>
            ) : events.length === 0 ? (
                <p className="no-events">No events found. Create your first event!</p>
            ) : (
                <div className="event-grid">
                    {events.map(event => (
                        <div key={event.id} className="event-card">
                            <div className="card-header">
                                <h3 className="event-title">{event.title}</h3>
                                <span className="event-type">{event.type}</span>
                            </div>

                            <div className="event-time">
                                {formatEventTime(event.time)}
                            </div>

                            <p className="event-description">{event.description}</p>

                            <div className="card-actions">
                                {isAdmin && (
                                    <button
                                        className="edit-button"
                                        onClick={() => {
                                            setCurrentEvent(event);
                                            setShowForm(true);
                                        }}
                                    >
                                        Edit
                                    </button>
                                )}
                                {isAdmin && (
                                    <button
                                        className="delete-button"
                                        onClick={() => handleDelete(event.id)}
                                    >
                                        Delete
                                    </button>
                                )}
                                <button onClick={()=>{
                                    handleRegistration(event);
                                }} className="register-button">
                                    Register
                                </button>
                            </div>
                        </div>
                    ))}
                </div>
            )}

            {events.length > 0 && (
                <div className="pagination">
                    <button
                        className="pagination-button"
                        disabled={pagination.page === 0}
                        onClick={() => setPagination(prev => ({ ...prev, page: prev.page - 1 }))}
                    >
                        Previous
                    </button>

                    <span className="page-info">
                        Page {pagination.page + 1} of {pagination.totalPages}
                    </span>

                    <button
                        className="pagination-button"
                        disabled={pagination.page >= pagination.totalPages - 1}
                        onClick={() => setPagination(prev => ({ ...prev, page: prev.page + 1 }))}
                    >
                        Next
                    </button>
                </div>
            )}
        </div>
    );
};

export default EventListPage;