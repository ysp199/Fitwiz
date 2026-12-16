import React, { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { getActivity, getActivityRecommendation } from '../services/api';
import { Box, Card, CardContent, Divider, Typography } from '@mui/material';

const ActivityDetail = () => {
    const {id} = useParams();
    const [activity, setActivity] = useState(null);
    const [recommendation, setRecommendation] = useState(null);
    const [loading, setLoading] = useState(true);
    const [activityError, setActivityError] = useState(null);
    const [recommendationLoading, setRecommendationLoading] = useState(true);

    useEffect(() => {
        let cancelled = false;

        const fetchActivity = async () => {
            setLoading(true);
            setActivityError(null);
            try {
                const response = await getActivity(id);
                if (!cancelled) setActivity(response.data);
            } catch (error) {
                if (!cancelled) {
                    setActivityError('Could not load this activity.');
                    console.error(error);
                }
            } finally {
                if (!cancelled) setLoading(false);
            }
        };

        const fetchRecommendation = async () => {
            setRecommendationLoading(true);
            try {
                const response = await getActivityRecommendation(id);
                if (!cancelled) setRecommendation(response.data);
            } catch (error) {
                // Recommendations are created asynchronously, so the activity can still display.
                if (!cancelled) setRecommendation(null);
                console.error(error);
            } finally {
                if (!cancelled) setRecommendationLoading(false);
            }
        };

        fetchActivity();
        fetchRecommendation();
        return () => { cancelled = true; };
    }, [id]);

    if (loading) {
        return <Typography>Loading...</Typography>
    }
    if (activityError || !activity) return <Typography>{activityError || 'Activity not found.'}</Typography>;

    return (
         <Box sx={{ maxWidth: 800, mx: 'auto', p: 2 }}>
            <Card sx={{ mb: 2 }}>
                <CardContent>
                    <Typography variant="h5" gutterBottom>Activity Details</Typography>
                    <Typography>Type: {activity.type}</Typography>
                    <Typography>Duration: {activity.duration} minutes</Typography>
                    <Typography>Calories Burned: {activity.caloriesBurned}</Typography>
                    <Typography>Date: {activity.createdAt ? new Date(activity.createdAt).toLocaleString() : '—'}</Typography>
                </CardContent>
            </Card>

            {recommendationLoading ? (
                <Typography>Loading AI recommendation...</Typography>
            ) : recommendation ? (
                <Card>
                    <CardContent>
                        <Typography variant="h5" gutterBottom>AI Recommendation</Typography>
                        <Typography variant="h6">Analysis</Typography>
                        <Typography paragraph>{recommendation.recommendations}</Typography>

                        <Divider sx={{ my: 2 }} />

                        <Typography variant="h6">Improvements</Typography>
                        {recommendation.improvements?.map((improvement, index) => (
                            <Typography key={index} paragraph>• {improvement}</Typography>
                        ))}

                        <Divider sx={{ my: 2 }} />

                        <Typography variant="h6">Suggestions</Typography>
                        {recommendation.suggestions?.map((suggestion, index) => (
                            <Typography key={index} paragraph>• {suggestion}</Typography>
                        ))}

                        <Divider sx={{ my: 2 }} />

                        <Typography variant="h6">Safety Guidelines</Typography>
                        {recommendation.safety?.map((safety, index) => (
                            <Typography key={index} paragraph>• {safety}</Typography>
                        ))}
                    </CardContent>
                </Card>
            ) : <Typography>AI recommendation is not available yet.</Typography>}
        </Box>
    )
}

export default ActivityDetail
