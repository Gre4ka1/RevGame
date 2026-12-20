package com.example.revgame2;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.revgame2.Entities.Buildings.Building;
import com.example.revgame2.Entities.Buildings.PublishingOffice;
import com.example.revgame2.Entities.City;
import com.example.revgame2.Entities.Entity;
import com.example.revgame2.Entities.Hex;
import com.example.revgame2.Entities.Soldier;
import com.example.revgame2.Entities.Squad;

import java.net.HttpRetryException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Timer;

public class Game {
    public GameActivity gameActivity;
    public ArrayList<Player> players = new ArrayList<>();
    public ArrayList<City> cities = new ArrayList<>();
    public Player humanPlayer;
    public static int step=0;
    private static Game instance;
    private Random random = new Random();
    public long lastStepLength = 0;
    public float scaleKoef = 1;
    public boolean showReputationFlag = false;

    public Fraction showReputationFraction;
    private ArrayList<ViewGroup> stateLayoutList = new ArrayList<>();
    public float globalX=0,globalY=0;
    public static final int HEXES_IN_LINE=12;
    public static int numberOflines;
    private Game() {
    }
    public static Game getInstance() {
        if (instance == null) {
            instance = new Game();
        }
        return instance;
    }
    public void setGameActivity(GameActivity gameActivity){
        this.gameActivity = gameActivity;
    }
    public void init(int width,int height, Context context) {

        Hex.SIZE_X=width/6;
        Hex.SIZE_Y= Hex.SIZE_X/Math.sqrt(3)*2;
        Hex.R=Hex.SIZE_Y/2;
        TextureManager.getInstance().init(context);
        //Hex.setTextures(hex4,hex2,moveDot2);

        double stepX = Hex.SIZE_X/2;
        double stepY = Math.sqrt((Hex.SIZE_Y/2)*(Hex.SIZE_Y/2)-(Hex.SIZE_X/2)*(Hex.SIZE_X/2))+Hex.SIZE_Y/2;
        Hex.stepY = stepY;


        for (int i = 0; i < 204; i++) {
            if ((i/12)%2==0){
                generateHex((float) (i%12*Hex.SIZE_X),(float) (i/12*stepY));
            }
            else {
                if (i%12==11)
                    continue;
                generateHex((float) (i%12*Hex.SIZE_X+stepX), (float) (i/12*stepY));
            }
            Hex h = Hex.hexes.get(Hex.hexes.size()-1);
            if (random.nextInt(10)==0 && h.relief!=Relief.WATER){
                City c = new City(h, random.nextInt(3)+1);
                cities.add(c);
                h.setCity(c);
                h.relief = Relief.FIELD;

            }
        }
        numberOflines=(int)(1f*Hex.hexes.size()/HEXES_IN_LINE + 0.99);
        smoothHexSurfaces();



        Player playerBlue = new Player(Fraction.BLUE);
        Player playerRed = new Player(Fraction.RED);
        Player playerYellow = new Player(Fraction.YELLOW);
        Player playerGreen = new Player(Fraction.GREEN);
        Player playerBlack = new Player(Fraction.BLACK);
        Player playerWhite = new Player(Fraction.WHITE);
        players.add(playerRed);
        players.add(playerBlue);
        players.add(playerYellow);
        players.add(playerGreen);
        players.add(playerBlack);
        players.add(playerWhite);
        humanPlayer=playerRed;
        playerBlue.initAI();
        playerYellow.initAI();
        playerGreen.initAI();
        playerBlack.initAI();
        playerWhite.initAI();





        Bitmap soldierRedTexture = BitmapFactory.decodeResource(context.getResources(),R.drawable.soldier_red);
        Bitmap soldierBlueTexture = BitmapFactory.decodeResource(context.getResources(),R.drawable.soldier_blue);
        Bitmap soldierYellowTexture = BitmapFactory.decodeResource(context.getResources(),R.drawable.soldier_yellow);
        Bitmap soldierGreenTexture = BitmapFactory.decodeResource(context.getResources(),R.drawable.soldier_green);
        Bitmap soldierBlackTexture = BitmapFactory.decodeResource(context.getResources(),R.drawable.soldier_black);
        Bitmap soldierWhiteTexture = BitmapFactory.decodeResource(context.getResources(),R.drawable.soldier_white);
        Soldier.addTexturesForPlayer(players.get(0),soldierRedTexture);
        Soldier.addTexturesForPlayer(players.get(1),soldierBlueTexture);
        Soldier.addTexturesForPlayer(players.get(2),soldierYellowTexture);
        Soldier.addTexturesForPlayer(players.get(3),soldierGreenTexture);
        Soldier.addTexturesForPlayer(players.get(4),soldierBlackTexture);
        Soldier.addTexturesForPlayer(players.get(5),soldierWhiteTexture);

        ArrayList<Hex> centersOfFractions = Hex.initReputation();

        for (Hex h : centersOfFractions) {
            //Player player = playerRed;
            /*for (Player p : players) {
                if (h.getReputation(p.fraction)>){
                    player=p;
                }
            }*/

            h.setSquad(new Soldier(h,h.getPrevailingPlayer()));
            h.getPrevailingPlayer().addSquad(h.getSquad());
        }
        growRepRegions(centersOfFractions,4,3);


        /*Hex tempHex=getFreeHex();
        tempHex.setSquad(new Soldier(tempHex,players.get(0)));
        tempHex.getSquad().player.addSquad(tempHex.getSquad());
        tempHex=getFreeHex();
        tempHex.setSquad(new Soldier(tempHex,players.get(1)));
        tempHex.getSquad().player.addSquad(tempHex.getSquad());
        tempHex=getFreeHex();
        tempHex.setSquad(new Soldier(tempHex,players.get(2)));
        tempHex.getSquad().player.addSquad(tempHex.getSquad());
        tempHex=getFreeHex();
        tempHex.setSquad(new Soldier(tempHex,players.get(2)));
        tempHex.getSquad().player.addSquad(tempHex.getSquad());*/




        gameActivity.binding.getRoot();
        stateLayoutList.add(gameActivity.binding.mainState);
        stateLayoutList.add(gameActivity.binding.squadSelectedState);
        stateLayoutList.add(gameActivity.binding.citySelectedState);
        stateLayoutList.add(gameActivity.binding.forestSelectedState);
        stateLayoutList.add(gameActivity.binding.swampSelectedState);
        stateLayoutList.add(gameActivity.binding.waterSelectedState);
        stateLayoutList.add(gameActivity.binding.fieldSelectedState);
        stateLayoutList.add(gameActivity.binding.mountainSelectedState);
        stateLayoutList.add(gameActivity.binding.buildingHexSelectedState);
        stateLayoutList.add(gameActivity.binding.selectFractionState);

        updateUI();
    }
    private void generateHex(float x, float y) {
        int t1 = random.nextInt(8);
        Relief r = Relief.FIELD;
        if (t1<3) r=Relief.FIELD;
        else if (t1<5) r=Relief.FOREST;
        else if (t1<6) r=Relief.MOUNTAIN;
        else if (t1<7) r=Relief.SWAMP;
        else if (t1<8) r=Relief.WATER;


        Hex.HexBackground back = r==Relief.WATER? Hex.HexBackground.WATER:(random.nextBoolean()?Hex.HexBackground.DESERT: Hex.HexBackground.GRASS);
        new Hex(x, y, r, back);
    }
    private void smoothHexSurfaces(){
        for(Hex hex:Hex.hexes){
            if (hex.getBackground()== Hex.HexBackground.WATER) continue;
            int desertCount = 0;
            int grassCount = 0;
            for(Hex h: hex.getNearestHexes()){
                if (h.getBackground()== Hex.HexBackground.DESERT) desertCount++;
                else if (h.getBackground()== Hex.HexBackground.GRASS) grassCount++;
            }
            if ((desertCount == 0 && grassCount > 0) ||
                    (grassCount-desertCount>=2))
                hex.setBackground(Hex.HexBackground.GRASS);
            else if ((grassCount == 0 && desertCount > 0) ||
                    (desertCount-grassCount>=2))
                hex.setBackground(Hex.HexBackground.DESERT);
        }
    }
    private void growRepRegions(ArrayList<Hex> centers, int steps, int hexPerStep){
        HashMap<Hex,Fraction> firstRepMap = new HashMap<>();
        ArrayList<ArrayList<Hex>> borderArrays = new ArrayList<>();
        IdentityHashMap<ArrayList<Hex>,Hex> borderToCenterMap = new IdentityHashMap<>();
        for (Hex center:centers) {
            HashSet<Hex> borderSet = new HashSet<>();
            for (Hex h : center.get36NearestHexes()){
                if (h.relief != Relief.WATER) {
                    firstRepMap.put(h, center.getPrevailingPlayer().fraction);

                }
                borderSet.addAll(h.getNearestHexes());
            }
            firstRepMap.put(center,center.getPrevailingPlayer().fraction);
            ArrayList<Hex> borderArr = new ArrayList<>();
            for (Hex h : borderSet) {
                if (!firstRepMap.containsKey(h) && h.relief!=Relief.WATER){
                    borderArr.add(h);
                }
            }
            borderArrays.add(borderArr);
            borderToCenterMap.put(borderArr,center);
        }
        for (int i = 0; i < steps; i++) {
            for (ArrayList<Hex> borderArr : borderArrays){
                for (int j = borderArr.size()-1; j >= 0; j--) {
                    if (firstRepMap.containsKey(borderArr.get(j))){
                        borderArr.remove(j);
                    }
                }
                for (int j = 0; j < hexPerStep; j++) {
                    if (!borderArr.isEmpty()){
                        Hex randomHex = borderArr.get(random.nextInt(borderArr.size()));
                        firstRepMap.put(randomHex,firstRepMap.get(borderToCenterMap.get(borderArr)));
                        borderArr.remove(randomHex);
                        randomHex.addReputation(firstRepMap.get(borderToCenterMap.get(borderArr)),2d);
                        for (Hex h : randomHex.getNearestHexes()){
                            if (!firstRepMap.containsKey(h) && !borderArr.contains(h) && h.relief!=Relief.WATER) borderArr.add(h);
                        }
                    }
                }
            }

        }
    }
    public void nextStep(){
        step+=1;


        for (Building b: Building.buildings) {
            b.isWorking=false;
            b.ownerPlayer=null;
            b.tryWork();
        }

        botsSteps();

        for (Player player:players) {
            for (Squad squad:player.squads) {
                squad.speedLost=squad.speed;
            }
        }


        Entity.unselect();
        updateUI();
    }

    private void botsSteps(){
        lastStepLength = System.currentTimeMillis();
        for (Player p:players) {
            if (p.ai!=null){
                p.ai.step();
            }
        }
        updateUI();
        lastStepLength = System.currentTimeMillis() - lastStepLength;
    }
    public void selectState(Entity entity){
        setGoneVisible();

        if (entity == null){
            gameActivity.binding.mainState.setVisibility(View.VISIBLE);
            return;
        } if (entity instanceof Squad) {
            if (((Squad) entity).player == humanPlayer){
                gameActivity.binding.squadSelectedState.setVisibility(View.VISIBLE);
                gameActivity.binding.fortifyButton.setVisibility(View.VISIBLE);
                if (((Squad) entity).hex.relief!=Relief.FIELD || ((Squad) entity).hex.getCity()!=null){
                    gameActivity.binding.fortifyButton.setVisibility(View.GONE);
                }
            }
            else {

            }
            return;
        } if (entity instanceof Hex){
            Hex h = (Hex) entity;

            if (h.getCity()!=null){
                gameActivity.binding.citySelectedState.setVisibility(View.VISIBLE);
                return;
            }
            if (h.relief == Relief.FIELD){

                if (h.getBuilding()==null){
                    gameActivity.binding.fieldSelectedState.setVisibility(View.VISIBLE);
//                    gameActivity.binding.removeInFieldButton.setVisibility(View.GONE);
//                    gameActivity.binding.buildFarmButton.setVisibility(View.VISIBLE);
//                    gameActivity.binding.buildFactoryButton.setVisibility(View.VISIBLE);
//                    //gameActivity.binding.buildBarracksButton.setVisibility(View.VISIBLE);
//                    gameActivity.binding.buildHangarButton.setVisibility(View.VISIBLE);
                } else {
                    if (h.getBuilding() instanceof PublishingOffice) gameActivity.binding.selectFractionState.setVisibility(View.VISIBLE);
                    else gameActivity.binding.buildingHexSelectedState.setVisibility(View.VISIBLE);
//                    gameActivity.binding.removeInFieldButton.setVisibility(View.VISIBLE);
//                    gameActivity.binding.buildFarmButton.setVisibility(View.GONE);
//                    gameActivity.binding.buildFactoryButton.setVisibility(View.GONE);
//                    //gameActivity.binding.buildBarracksButton.setVisibility(View.GONE);
//                    gameActivity.binding.buildHangarButton.setVisibility(View.GONE);
                }
                return;
            }
            if (h.relief == Relief.FOREST){
                if (h.getBuilding()==null){
                    gameActivity.binding.forestSelectedState.setVisibility(View.VISIBLE);
                } else {
                    gameActivity.binding.buildingHexSelectedState.setVisibility(View.VISIBLE);
                }
                return;
            }
            if (h.relief == Relief.MOUNTAIN) {
                if (h.getBuilding()==null){
                    gameActivity.binding.mountainSelectedState.setVisibility(View.VISIBLE);
                } else {
                    gameActivity.binding.buildingHexSelectedState.setVisibility(View.VISIBLE);
                }
                return;
            }
            if (h.relief == Relief.SWAMP) {
                if (h.getBuilding()==null){
                    gameActivity.binding.swampSelectedState.setVisibility(View.VISIBLE);
                } else {
                    gameActivity.binding.buildingHexSelectedState.setVisibility(View.VISIBLE);
                }
                return;
            }
            if (h.relief == Relief.WATER) {
                if (h.getBuilding()==null){
                    gameActivity.binding.waterSelectedState.setVisibility(View.VISIBLE);
                } else {
                    gameActivity.binding.buildingHexSelectedState.setVisibility(View.VISIBLE);
                }
                return;
            }

            return;
        } /*if (entity instanceof City) {
            gameActivity.binding.citySelectedState.setVisibility(View.VISIBLE);
            return;
        }*/
    }
    private void setGoneVisible(){
        for (ViewGroup layout:stateLayoutList) {
            layout.setVisibility(View.GONE);
        }
    }
    public float[] getScreenCoordinates(float x, float y){
        float[] res = new float[2];
        res[0] = (x+globalX)*scaleKoef;
        res[1] = (y+globalY)*scaleKoef;
        return res;
    }

    public float[] getRealCoordinates(float x,float y){
        float[] res = new float[2];
        res[0] = (x/scaleKoef-globalX);
        res[1] = (y/scaleKoef-globalY);
        return res;
    }



    public void updateUI(){
        updateTopTable();
    }
    private void updateTopTable(){
        gameActivity.binding.moneyCounter.setText(humanPlayer.getMoney()+"");
        gameActivity.binding.resourceCounter.setText(humanPlayer.getResources()+"");
    }
    public Hex getFreeHex(){
        Hex h = Hex.hexes.get(random.nextInt(Hex.hexes.size()-1));
        while (h.getSquad()!=null || h.relief==Relief.WATER){
            h=Hex.hexes.get(random.nextInt(Hex.hexes.size()-1));
        }
        return h;
    }

}
