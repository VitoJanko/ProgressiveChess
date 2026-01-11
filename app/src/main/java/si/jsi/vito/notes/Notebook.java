package si.jsi.vito.notes;
import android.content.Context;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;

import si.jsi.vito.gameflow.GameController;
import si.jsi.vito.rules.Chessboard;


public class Notebook {
	private HashMap <String, History> positions;
	private HashMap <String, History> bitPositions;
	private static String default_name = "Positions.txt";
	private static String default_bitName = "PositionsHashed.txt";
	private Context context;
	private GameController controller;
	private String name;
	private String bitName;

	public Notebook(Context context, GameController controller){
		this(default_name,default_bitName,context,controller);
	}

	public Notebook(String name, String bitName, Context context, GameController controller){
		this.context = context;
		this.name = name;
		this.bitName = bitName;
		this.controller = controller;
		positions = new HashMap<String, History>();
		bitPositions = new HashMap <String, History>();
		loadPositions(positions,name);
		loadPositions(bitPositions,bitName);
	}

	public int getGameNumber(String position){
		if(positions.containsKey(position))
			return positions.get(position).returnGames();
		else
			return 0;
	}
	
	public double getEvaluation(String position){
		if(positions.containsKey(position))
			return positions.get(position).returnEvaluation();
		else
			return 0;
	}

	public int getBitGameNumber(String position){
		if(positions.containsKey(position))
			return positions.get(position).returnGames();
		else
			return 0;
	}

	public double getBitEvaluation(String position){
		if(bitPositions.containsKey(position))
			return bitPositions.get(position).returnEvaluation();
		else
			return 0;
	}

	public boolean hasPosition(String position){
		return positions.containsKey(position);
	}
	public boolean hasBitPosition(String position){
		return bitPositions.containsKey(position);
	}

	public void recordGame(GameHistory gameHistory){
		for(String position : gameHistory.getPositions()) {
			updatePosition(position, gameHistory.hashPosition(position), gameHistory.getScore());
		}
		savePositions(positions,name);
		savePositions(bitPositions,bitName);
		saveGame(gameHistory);
	}

	public File getStorageDir(Context context, String folderName, String fileName) {
		File dir = new File(context.getExternalFilesDir(null), folderName);
		if (!dir.mkdirs()) {
			Log.d("chesstest", "Directory not created");
		}
		File file = new File(dir, fileName);
		return file;
	}

	/* Checks if external storage is available for read and write */
	public boolean isExternalStorageWritable() {
		String state = Environment.getExternalStorageState();
		if (Environment.MEDIA_MOUNTED.equals(state)) {
			return true;
		}
		return false;
	}

	private void saveGame(GameHistory gameHistory){
		Calendar c = Calendar.getInstance();
		SimpleDateFormat parserSDF=new SimpleDateFormat("yyyyMMddHHmmss");
		String date = parserSDF.format(c.getTime());

		if (!isExternalStorageWritable()) {
			Log.d("chesstest", "Can't write");
			return;
		}
		File file = getStorageDir(context, "Games", date+".txt");
		FileOutputStream stream = null;
		try {
			stream = new FileOutputStream(file);

			parserSDF=new SimpleDateFormat("yyyy.MM.dd");
			date = parserSDF.format(c.getTime());
			String white = "Progressive Chess computer program v2.0";
			String black = "Progressive Chess computer program v2.0";
			if(controller.isPlayerWhite()) white = "Player";
			if(controller.isPlayerBlack()) black = "Player";
			String result = "1/2-1/2";
			if(gameHistory.getScore()==1) result = "1-0";
			if(gameHistory.getScore()==-1) result = "0-1";

			stream.write("[Site \"www.ailab.si/progressive-chess\"]\n".getBytes());
			stream.write(("[Date \""+date+"\"]\n").getBytes());
			stream.write(("[White \""+white+"\"]\n").getBytes());
			stream.write(("[Black \""+black+"\"]\n").getBytes());
			stream.write(("[Result \""+result+"\"]\n").getBytes());
			stream.write("\n".getBytes());

			for(int i = 0; i<gameHistory.getMoves().size(); i++){
				if(gameHistory.getMoves().get(i).length()>0) {
					stream.write((FENFormat(gameHistory.getPositions().get(i)) + "\n").getBytes());
					stream.write((gameHistory.getMoves().get(i) + "\n").getBytes());
				}
			}
			stream.write((FENFormat(gameHistory.getPositions().get(gameHistory.getPositions().size()-1))+"\n")
					.getBytes());
			stream.write("\n".getBytes());
			stream.write(result.getBytes());

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try{stream.close();}catch (Exception e){e.printStackTrace();}
		}
	}

	private String FENFormat(String FEN){
		return "[FEN " +FEN+"]";
	}


	private void savePositions(HashMap<String,History> positions, String name) {
		if (!isExternalStorageWritable()) {
			Log.d("chesstest", "Can't write");
			return;
		}
		File file = getStorageDir(context, "History", name);
		FileOutputStream stream = null;
		try {
			stream = new FileOutputStream(file);
			for (String key : positions.keySet()) {
				History h = positions.get(key);
				stream.write((key + ", " + h.won + ", " + h.lost + ", " + h.played+"\n").getBytes());
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try{stream.close();}catch (Exception e){e.printStackTrace();}
		}
	}

	private void loadPositions(HashMap<String,History> positions, String name){
		FileInputStream in = null;
		try{
			if(!isExternalStorageWritable()){
				Log.d("chesstest","Can't write");
				return;
			}
			File file = getStorageDir(context, "History",name);
			int length = (int) file.length();
			byte[] bytes = new byte[length];
			in = new FileInputStream(file);
			in.read(bytes);
			String contents = new String(bytes);
			for(String line : contents.split("\n")){
				String[] tokens = line.split(",");
				if(tokens.length>=3){
					String position = tokens[0];
					int won = Integer.valueOf(tokens[1].replaceAll("\\s+",""));
					int lost = Integer.valueOf(tokens[2].replaceAll("\\s+",""));
					int played = Integer.valueOf(tokens[3].replaceAll("\\s+",""));
					positions.put(position, new History(won,lost,played));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally {
			try{in.close();}catch (Exception e){e.printStackTrace();}
		}
	}
	
	private void updatePosition(String position, String bitPosition, int score){
		if(positions.containsKey(position))
			positions.get(position).update(score);
		else
			positions.put(position, new History(score));

		if(bitPositions.containsKey(bitPosition))
			bitPositions.get(bitPosition).update(score);
		else
			bitPositions.put(bitPosition, new History(score));
	}

	public void clearNotebook(){
		positions.clear();
		bitPositions.clear();
	}

	public void displayPositons(int number){
		for(String key : positions.keySet()){
			History h = positions.get(key);
			if(h.won + h.lost >=number){
				System.out.println("Won: "+h.won);
				System.out.println("Lost: "+h.lost);
				System.out.println(Chessboard.getChessboardFromFEN(key));
				System.out.println();
			}
		}
	}
}

class History{
	int won = 0;
	int lost = 0; 
	int played = 0;
	
	History(int won, int lost, int played){
		this.won = won;
		this.lost = lost;
		this.played = played;
	}

	History(int score){
		this(0,0,0);
		update(score);
	}

	void update(int score){
		played++;
		if(score==1 || score == 0) won++;
		if(score==-1 || score == 0) lost++;
	}

	double returnEvaluation(){
		return ((won+1)/(double)(won+lost+2))-0.5;
	}
	
	int returnGames(){
		return played;
	}
}
