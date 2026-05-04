import React, {useEffect, useState} from "react";
import {useAuth} from "../AuthContext.jsx";
import {format, isValid} from "date-fns";
import axios from "axios";


function MyRegistrations () {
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
    const handleDelete = async (id) => {
        if (window.confirm('Are you sure you want to delete your registration?')) {
            try {
                await axios.delete(`http://localhost:8080/api/registration/${id}`,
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
    const [events, setEvents] = useState([]);
    const [loading, setLoading] = useState(true);
    const [pagination, setPagination] = useState({
        page: 0,
        size: 10,
        totalPages: 0,
        sortBy: 'event.time'
    });
    const token = localStorage.getItem('token');
    const { user, isAuthenticated } = useAuth();
    const username = user?.username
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
                response = await axios.get(`http://localhost:8080/api/registration/user/${username}`, {
                    params,
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                });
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
    return (
        <div className="event-container">
            <div className="event-header">
                <h1>Event Management</h1>
            </div>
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
                                    <button
                                        className="delete-button"
                                        onClick={() => handleDelete(registration.id)}
                                    >
                                        Delete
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
}
export default MyRegistrations;