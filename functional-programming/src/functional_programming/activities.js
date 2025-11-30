// activites.js

const fs = require('node.fs');

export class Activity {
    constructor({start, stop, description}) {
        this.start = start;
        this.stop = stop;
        this.description = description;
    }

    function duration() {
        return this.stop - this.start;
    }
}

export function parse_line(line) {
    // Do the parsing
    start = new Date(2025, 11, 30, 3, 7, 5);
    stop = new Date(2025, 11, 30, 5, 7, 9);
    description = 'foo';
    return {'start': start,
            'stop': stop,
            'description': description};
}

export function make_activity() {
    const activities_text = fs.readFileSync('time.txt', 'utf8');
    const lines = activities_text.split('\r?\n');
    lines.forEach(line => {
        activity_details = parse_line(line);
        activity = new Activity(activity_details);
        console.log(activity);
    });
}
