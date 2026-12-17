import { Box, Button, FormControl, InputLabel, MenuItem, Select, TextField } from '@mui/material';
import React, { useState } from 'react';
import { addActivity } from '../services/api';

const metricFieldsByType = {
    RUNNING: ['distance', 'averageSpeed', 'pace', 'averageHeartRate', 'maxHeartRate', 'steps', 'elevationGain', 'cadence'],
    WALKING: ['distance', 'averageSpeed', 'averageHeartRate', 'maxHeartRate', 'steps', 'incline', 'elevationGain'],
    CYCLING: ['distance', 'averageSpeed', 'averageHeartRate', 'maxHeartRate', 'cadence', 'elevationGain'],
    SWIMMING: ['distance', 'averageHeartRate', 'maxHeartRate', 'laps', 'strokeCount', 'pace'],
    WEIGHT_TRAINING: ['sets', 'reps', 'weight', 'restSeconds', 'averageHeartRate'],
    YOGA: ['averageHeartRate'],
    HIIT: ['sets', 'reps', 'averageHeartRate', 'maxHeartRate', 'restSeconds'],
    CARDIO: ['distance', 'averageSpeed', 'averageHeartRate', 'maxHeartRate'],
    STRETCHING: ['averageHeartRate'],
    OTHER: ['averageHeartRate'],
};

const initialActivity = () => ({
    type: 'RUNNING', duration: '', caloriesBurned: '', startTime: '', additionalMetrics: {},
});

const ActivityForm = ({ onActivityAdded }) => {
    const [activity, setActivity] = useState(initialActivity);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');

    const handleSubmit = async (event) => {
        event.preventDefault();
        setSaving(true);
        setError('');
        const payload = {
            ...activity,
            duration: Number(activity.duration),
            caloriesBurned: Number(activity.caloriesBurned),
            startTime: activity.startTime || null,
            additionalMetrics: Object.fromEntries(
                Object.entries(activity.additionalMetrics)
                    .filter(([, value]) => value !== '')
                    .map(([key, value]) => [key, Number(value)])
            ),
        };

        try {
            await addActivity(payload);
            setActivity(initialActivity());
            onActivityAdded?.();
        } catch (requestError) {
            setError(requestError.response?.data?.detail || 'Could not save activity. Please try again.');
            console.error(requestError);
        } finally {
            setSaving(false);
        }
    };

    const metricFields = metricFieldsByType[activity.type] || [];

    return (
        <Box component="form" onSubmit={handleSubmit} sx={{ mb: 4 }}>
            <FormControl fullWidth sx={{ mb: 2 }}>
                <InputLabel id="activity-type-label">Activity Type</InputLabel>
                <Select
                    labelId="activity-type-label"
                    label="Activity Type"
                    value={activity.type}
                    onChange={(event) => setActivity({ ...activity, type: event.target.value, additionalMetrics: {} })}
                >
                    {Object.keys(metricFieldsByType).map((type) => (
                        <MenuItem key={type} value={type}>{type.replaceAll('_', ' ')}</MenuItem>
                    ))}
                </Select>
            </FormControl>

            <TextField fullWidth required label="Duration (Minutes)" type="number" inputProps={{ min: 1 }}
                sx={{ mb: 2 }} value={activity.duration}
                onChange={(event) => setActivity({ ...activity, duration: event.target.value })} />
            <TextField fullWidth required label="Calories Burned" type="number" inputProps={{ min: 1 }}
                sx={{ mb: 2 }} value={activity.caloriesBurned}
                onChange={(event) => setActivity({ ...activity, caloriesBurned: event.target.value })} />
            <TextField fullWidth label="Start Time" type="datetime-local" InputLabelProps={{ shrink: true }}
                sx={{ mb: 2 }} value={activity.startTime}
                onChange={(event) => setActivity({ ...activity, startTime: event.target.value })} />

            {metricFields.map((key) => (
                <TextField key={key} fullWidth label={key.replace(/[A-Z]/g, (letter) => ` ${letter}`).replace(/^./, (letter) => letter.toUpperCase())}
                    type="number" inputProps={{ min: 0, step: 'any' }} sx={{ mb: 2 }}
                    value={activity.additionalMetrics[key] ?? ''}
                    onChange={(event) => setActivity({
                        ...activity,
                        additionalMetrics: { ...activity.additionalMetrics, [key]: event.target.value },
                    })} />
            ))}

            {error && <Box role="alert" sx={{ color: 'error.main', mb: 2 }}>{error}</Box>}
            <Button type="submit" variant="contained" disabled={saving}>
                {saving ? 'Saving…' : 'Add Activity'}
            </Button>
        </Box>
    );
};

export default ActivityForm;
