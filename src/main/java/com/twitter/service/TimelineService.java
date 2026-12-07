package com.twitter.service;

import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.dto.timeline.TimelinePage;

public interface TimelineService {

    TimelinePage homeTimeline(String viewerUsername, TimelineCursor cursor);

    TimelinePage userPosts(String authorUsername, TimelineCursor cursor);
}
