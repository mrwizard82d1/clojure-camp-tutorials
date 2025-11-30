#!/usr/bin/env python3

class Activity:
    def __init__(start, stop, description):
        self._start = start
        self._stop = stop
        self._description = description

    def stop(at):
        self._stop = at

    def duration():
        return self._stop - self._start


def parse_line(line):
    # Do the parsing
    start = 3
    stop = 5
    description = 'foo'
    return start, stop, description


def __main__():
    line = read()
    (start, stop, description) = parse_line(line)
    activity = Activity(start, stop, description)
    # Do something with the activity.
    print(activity)
