import React, { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { getActivity, getActivityRecommendation, retryActivityRecommendation } from '../services/api';
import { Box, Button, Card, CardContent, Divider, Typography } from '@mui/material';

const ActivityDetail = () => {
    const {id} = useParams();
    const [activity, setActivity] = useState(null);
    const [recommendation, setRecommendation] = useState(null);
    const [loading, setLoading] = useState(true);
    const [activityError, setActivityError] = useState(null);
    const [recommendationLoading, setRecommendationLoading] = useState(true);
    const [retrying, setRetrying] = useState(false);
    const [recommendationPollKey, setRecommendationPollKey] = useState(0);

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

        let retryTimer;
        const fetchRecommendation = async (attempt = 0) => {
            setRecommendationLoading(true);
            try {
                const response = await getActivityRecommendation(id);
                if (!cancelled) {
                    setRecommendation(response.data);
                    if (response.data.status === 'PENDING' && attempt < 40) {
                        retryTimer = window.setTimeout(() => fetchRecommendation(attempt + 1), 2000);
                    }
                }
            } catch (error) {
                if (!cancelled) {
                    setRecommendation(null);
                    if (error.response?.status === 404 && attempt < 40) {
                        retryTimer = window.setTimeout(() => fetchRecommendation(attempt + 1), 2000);
                    } else {
                        console.error(error);
                    }
                }
            } finally {
                if (!cancelled) setRecommendationLoading(false);
            }
        };

        fetchActivity();
        fetchRecommendation();
        return () => {
            cancelled = true;
            window.clearTimeout(retryTimer);
        };
    }, [id, recommendationPollKey]);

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
                        {recommendation.status === 'FAILED' && (
                            <>
                                <Typography color="error" paragraph>Analysis failed. You can retry it.</Typography>
                                <Button disabled={retrying} onClick={async () => {
                                    setRetrying(true);
                                    try {
                                        const response = await retryActivityRecommendation(id);
                                        setRecommendation(response.data);
                                        setRecommendationPollKey((value) => value + 1);
                                    } catch (error) {
                                        console.error(error);
                                    } finally {
                                        setRetrying(false);
                                    }
                                }}>{retrying ? 'Retrying…' : 'Retry analysis'}</Button>
                            </>
                        )}
                        {recommendation.status === 'PENDING' && <Typography>Analysis is queued…</Typography>}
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
