import javax.sound.midi.*;
import java.io.File;
import java.util.List;
import java.util.ArrayList;

/*
 * Reads a MIDI file and extracts all the notes from track 0.
 * Track 0 is the melody track
 */
public class MidiParser
{
	/*
	 * Opens the MIDI file and loops through every event in track 0.
	 * getData2() returns the velocity and if it is 0 then that note isn't played.
	 * Returns a list of note name strings.
	 */
	public static List<String> parse(String filename)
	{
		List<String> notes = new ArrayList<String>();
		try
		{
			Sequence seq = MidiSystem.getSequence(new File(filename));
			Track track = seq.getTracks()[0];
			for (int i = 0; i < track.size(); i++)
			{
				MidiEvent event = track.get(i);
				MidiMessage msg = event.getMessage();
				if (msg instanceof ShortMessage)
				{
					ShortMessage sm = (ShortMessage) msg;
					if (sm.getCommand() == ShortMessage.NOTE_ON && sm.getData2() > 0)
						notes.add(NoteState.toNoteName(sm.getData1()));
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return notes;
	}
}
