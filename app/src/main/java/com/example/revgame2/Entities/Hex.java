package com.example.revgame2.Entities;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;

import com.example.revgame2.ConstantManager;
import com.example.revgame2.Entities.Buildings.Building;
import com.example.revgame2.Entities.Buildings.Fort;
import com.example.revgame2.Entities.Buildings.Road;
import com.example.revgame2.Entities.Buildings.Trench;
import com.example.revgame2.Fraction;
import com.example.revgame2.Game;
import com.example.revgame2.Player;
import com.example.revgame2.Relief;
import com.example.revgame2.TextureManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;

public class Hex extends Entity{
    public static ArrayList<Hex> hexes = new ArrayList<>();
    private float x,y;
    private int xQ,yQ,zQ;
    public float globalX,globalY;
    public float screenX,screenY;
    public float scaleKoef;
    public Rect rect;
    private static Paint selectedPaint = new Paint();
    public ArrayList<Bitmap> trenchTextureList = new ArrayList<>();
    public static double stepY;

    private HashMap<Fraction,Double> reputation = new HashMap<>();
    public static HashMap<Player,Paint> reputationPaints = new HashMap<>();
    public static int SIZE_X;
    public static double SIZE_Y;
    public static double R;
    private HexBackground background;
    public static ArrayList<Hex> moveDotHexList=new ArrayList<>();
    public static ArrayList<Hex> attackDotHexList=new ArrayList<>();
    private Path hexPath= new Path();

    public Relief relief;

    private Squad squad;
    private City city;
    private Building building;
    private static Random random = new Random();

    static {
        selectedPaint.setARGB(80,80,60,0);
    }


    public Hex(float x, float y, Relief relief, HexBackground back) {
        super(null,TextureManager.getInstance().hexBackgroundTextureMap.get(back));
        this.x = x;
        this.y = y;
        this.relief=relief;
        this.background=back;
        int[] temp = getCubeCords(x,y);
        this.xQ=temp[0];
        this.yQ=temp[1];
        this.zQ=temp[2];
        hexes.add(this);
        if (paint==null) paint = new Paint();

    }
    public enum HexBackground {
        GRASS, DESERT, WATER;
    }
    private static int[] getCubeCords(float x, float y){
        int[] r = new int[3];
        x=x-SIZE_X/2f;
        y= (float) (y-SIZE_Y/2f);

        double xqd = (Math.sqrt(3)*x - y)/(3*R);
        double yqd = (2*y)/(3*R);
        double zqd = -xqd - yqd;

        int xq = (int) Math.round(xqd);
        int yq = (int) Math.round(yqd);
        int zq = (int) Math.round(zqd);

        if (Math.abs(xq-xqd)>Math.abs(yq-yqd) && Math.abs(xq-xqd)>Math.abs(zq-zqd)) xq=-yq-zq;
        else if (Math.abs(yq-yqd)>Math.abs(xq-xqd) && Math.abs(yq-yqd)>Math.abs(zq-zqd)) yq=-xq-zq;
        else if (Math.abs(zq-zqd)>Math.abs(yq-yqd) && Math.abs(zq-zqd)>Math.abs(xq-xqd)) zq=-yq-xq;

        r[0]=xq;
        r[1]=yq;
        r[2]=zq;

        return r;
    }
    private static double[] getDekartCords(float xQ, float yQ) {
        double[] r = new double[2];
        r[0] = Math.sqrt(3)*R*(xQ+yQ/2);
        r[1] = 1.5*R*yQ;
        return r;
    }


    public void draw(Canvas canvas){
        float[] screenCord = Game.getInstance().getScreenCoordinates(x,y);
        screenX = screenCord[0];
        screenY= screenCord[1];
        scaleKoef=Game.getInstance().scaleKoef;
        rect=new Rect((int) screenX, (int) screenY, (int) (screenX+SIZE_X*scaleKoef), (int) (screenY+ SIZE_Y*scaleKoef));
        canvas.drawBitmap(TextureManager.getInstance().hexBackgroundTextureMap.get(background), null, rect,paint);
        canvas.drawBitmap(TextureManager.getInstance().hexReliefTextureMap.get(relief),null,rect,paint);
        if (Entity.selectedEntity==this) drawSelected(canvas);
        canvas.drawBitmap(TextureManager.getInstance().getOutlineTexture(),null,rect,paint);
    }
    public void drawSelected(Canvas canvas){
        hexPath = getHexPath();
        canvas.drawPath(hexPath,selectedPaint);
    }

    public void drawMoveDot(Canvas canvas){
        //canvas.drawBitmap(TextureManager.getInstance().getMoveDotTexture(),screenX+SIZE_X*Game.getInstance().scaleKoef*0.4f,screenY+SIZE_Y*Game.getInstance().scaleKoef*0.4f,paint);
        canvas.drawBitmap(TextureManager.getInstance().getMoveDotTexture(),null, new Rect((int) (screenX+SIZE_X*scaleKoef*0.4), (int) (screenY+SIZE_Y*scaleKoef*0.4),
                (int) (screenX+SIZE_X*scaleKoef*0.6), (int) (screenY+SIZE_Y*scaleKoef*0.6)),paint);
    }
    public void drawAttackDot(Canvas canvas){
        canvas.drawBitmap(TextureManager.getInstance().getMoveDotTexture(),null, new Rect((int) (screenX+SIZE_X*scaleKoef*0.3), (int) (screenY+SIZE_Y*scaleKoef*0.3),
                (int) (screenX+SIZE_X*scaleKoef*0.7), (int) (screenY+SIZE_Y*scaleKoef*0.7)),paint);    }
    public void drawReputation(Canvas canvas) {
        if (Game.getInstance().showReputationFraction==null) Game.getInstance().showReputationFraction = Game.getInstance().humanPlayer.fraction;
        if (relief==Relief.WATER)
            return;
        //Game.getInstance().showReputationFraction= Fraction.RED;
        hexPath = getHexPath();

        canvas.drawPath(hexPath,ConstantManager.paintRepMap.get(getReputation(Game.getInstance().showReputationFraction)));
    }

    @Override
    public void select() {
        super.select();
        texture=noSelectedTexture;
    }

    private Path getHexPath(){
        Path path = new Path();

        for (int i = 0;i<6;i++) {
            double angle = Math.toRadians((i * 60 + 90));

            float xt = (float) (x+SIZE_X/2 + SIZE_Y/2 * Math.cos(angle));
            float yt = (float) (y+SIZE_Y/2 + SIZE_Y/2 * Math.sin(angle));
            float[] tempCoord = Game.getInstance().getScreenCoordinates(xt,yt);
            xt=tempCoord[0];
            yt=tempCoord[1];
            if (i == 0) {
                path.moveTo(xt, yt);
            } else {
                path.lineTo(xt, yt);
            }
        }
        path.close();
        return path;
    }
    public void drawBuilding(Canvas canvas){
        if (building!=null) {
            building.draw(canvas);
        }
    }


    public static Hex getClickedHex(float cx, float cy){
        int[] cubeCoords = getCubeCords(cx,cy);
        double[] coords = getDekartCords(cubeCoords[0],cubeCoords[1]);
        coords[0]+=SIZE_X/2d;
        coords[1]+=SIZE_Y/2d;
        if (coords[0]<=0 || coords[0]>= SIZE_X*Game.HEXES_IN_LINE ||
        coords[1]<=0 || coords[1] >= SIZE_Y+stepY*(Game.numberOflines-1)){
            return null;
        }

        int lineNumber = (int)(coords[1] / stepY);
        if (lineNumber%2==0){
            int numberInLine = (int)(coords[0]/SIZE_X);
            if ((int) (lineNumber*Game.HEXES_IN_LINE - lineNumber*0.5 + numberInLine) < hexes.size())
                return hexes.get((int) (lineNumber*Game.HEXES_IN_LINE - lineNumber*0.5 + numberInLine));
        } else {
            int numberInLine = (int)((coords[0]-SIZE_X/2)/SIZE_X);
            if ((int) (lineNumber*Game.HEXES_IN_LINE - (lineNumber-1)*0.5 + numberInLine) < hexes.size())
                return hexes.get((int) (lineNumber*Game.HEXES_IN_LINE - (lineNumber-1)*0.5 + numberInLine));
        }
        return null;

        /*float minDist=1000;
        Hex minDistHex = hexes.get(0);
        for (Hex h:hexes) { //пиздец
            if (Math.hypot(h.x+SIZE_X/2 - cx,h.y+SIZE_Y/2 - cy)<minDist){
                minDist= (float) Math.hypot(h.x+SIZE_X/2 - cx,h.y+SIZE_Y/2 - cy);
                minDistHex=h;
            }
        }
        if (minDist<=SIZE_Y*0.5) {
            //if (minDistHex.relief==Relief.WATER) return null;
            return minDistHex;
        }
        return null;*/
    }
    public void onTouch(){
        if (Hex.moveDotHexList.contains(this)){
            if (Entity.selectedEntity instanceof Squad){
                if (squad!=null && squad.hidden){
                    squad.hidden=false;
                    squad.tempDefenceKoef=ConstantManager.DISCLOSED_SQUAD_DEFENCE_KOEF;
                    squad.tempDefenceTurn = Game.step;
                    Game.getInstance().gameActivity.binding.gameView.invalidate();
                }
                else {
                    ((Squad) Entity.selectedEntity).move(this);
                    if (((Squad) Entity.selectedEntity).speedLost == 0) {
                        unselect();
                    }
                }
            } else
                System.err.println("Hex.onTouch() Try to move to this hex. Selected entity is not squad.");
            return;
        }
        if (Hex.attackDotHexList.contains(this)){
            if (Entity.selectedEntity instanceof Squad){
                ((Squad) Entity.selectedEntity).attack(squad);
                if (((Squad) Entity.selectedEntity).speedLost==0){
                    unselect();
                }
            } else
                System.err.println("Hex.onTouch() Try to attack to this hex. Selected entity is not squad.");
            return;
        }

        if (Entity.selectedEntity == null){
            if (squad != null)
                squad.select();
            else
                select();
            return;
        }
        if (Entity.selectedEntity instanceof Squad){
            if (Entity.selectedEntity == squad)
                select();
            else{
                if (squad != null)
                    squad.select();
                else
                    select();
            }
            return;
        }
        if (Entity.selectedEntity instanceof Hex){
            if (Entity.selectedEntity==this)
                unselect();
            else {
                if (squad != null)
                    squad.select();
                else
                    select();
            }
            return;
        }
        /*if (Entity.selectedEntity instanceof City){
            if (Entity.selectedEntity==city)
                unselect();
            else {
                if (squad != null)
                    squad.select();
                else
                    select();
            }
            return;
        }*/

    }

    public ArrayList<Hex> getNearestHexes(){
        ArrayList<Hex> temp = getAllNearestHexes();

        while (temp.contains(null))
            temp.remove(null);
        return temp;
    }
    public ArrayList<Hex> getAllNearestHexes(){
        ArrayList<Hex> temp = new ArrayList<>();
        temp.add(getClickedHex(x+globalX+SIZE_X*1.5f, (float) (y+globalY+SIZE_Y*0.5f)));
        temp.add(getClickedHex(x+globalX+SIZE_X,y+globalY));
        temp.add(getClickedHex(x+globalX,y+globalY));
        temp.add(getClickedHex(x+globalX-SIZE_X*0.5f, (float) (y+globalY+SIZE_Y*0.5f)));
        temp.add(getClickedHex(x+globalX, (float) (y+globalY+SIZE_Y)));
        temp.add(getClickedHex(x+globalX+SIZE_X, (float) (y+globalY+SIZE_Y)));
        return temp;
    }
    public ArrayList<Hex> get36NearestHexes(){
        HashSet<Hex> hexSet = new HashSet<>();
        ArrayList<Hex> list = getNearestHexes();
        for (Hex h:list) {
            hexSet.addAll(h.getNearestHexes());
        }
        hexSet.remove(this);
        return new ArrayList<>(hexSet);
    }
    public static boolean isPlayersSquadNear(Hex hex, Player player){
        for (Hex h:hex.getNearestHexes()) {
            if (h.getSquad() != null && h.getSquad().player == player)
                return true;
        }
        if (hex.getSquad() != null && hex.getSquad().player == player)
            return true;
        return false;
    }
    public static ArrayList<Hex> initReputation(){
        Game game = Game.getInstance();
        for (Hex h:hexes) {
            if (h.relief!=Relief.WATER) {
                for (Player player : game.players) {
                    h.reputation.put(player.fraction, (double) random.nextInt(3));
                }
            }
        }
        ArrayList<Hex> centers = new ArrayList<>();
        for (int i = 0; i < game.players.size();) {
            Hex cityHex = game.cities.get(random.nextInt(game.cities.size())).hex;
            boolean flag = true;
            for (Fraction fr:cityHex.reputation.keySet())
                if (cityHex.reputation.get(fr)>=3) flag=false;
            if (flag){
                for (Hex h : cityHex.get36NearestHexes()) {
                    if (h.relief==Relief.WATER) continue;
                    h.reputation.put(game.players.get(i).fraction,h.reputation.get(game.players.get(i).fraction)+2);
                }
                for (Hex h : cityHex.getNearestHexes()){
                    if (h.relief==Relief.WATER) continue;
                    h.reputation.put(game.players.get(i).fraction,h.reputation.get(game.players.get(i).fraction)+1);
                }
                cityHex.reputation.put(game.players.get(i).fraction,5d);
                centers.add(cityHex);
                i++;
            }
        }

        for (Player player:game.players) {
            Paint p = new Paint();
            p.setStrokeWidth(10);
            switch (player.fraction){
                case RED:
                    p.setColor(Color.RED);
                    break;
                case BLUE:
                    p.setColor(Color.BLUE);
                    break;
                case YELLOW:
                    p.setColor(Color.YELLOW);
                    break;
                case GREEN:
                    p.setColor(Color.GREEN);
                    break;
                case BLACK:
                    p.setColor(Color.BLACK);
                    break;
                case WHITE:
                    p.setColor(Color.WHITE);
                    break;

            }
            reputationPaints.put(player,p);
        }
        return centers;
    }
    public boolean spawnSquad(Squad newSquad){
        if (newSquad.player.getMoney() >= newSquad.cost && squad==null && getReputation(newSquad.player.fraction) >= ConstantManager.LOYALITY_REPUTATION_LIMIT &&
                city.squadDrafted<ConstantManager.squadCityLimitMap.get(city.level)){
            squad=newSquad;
            squad.player.addSquad(squad);
            newSquad.player.spendMoney(ConstantManager.SPAWN_SOLDIER_COST);
            city.squadDrafted++;
            return true;
        }

        return false;
    }
    public void buildRoad(Player player){
        if ((relief==Relief.MOUNTAIN || relief==Relief.SWAMP) && building==null){
            if (player.getResources()>= ConstantManager.ROAD_COST) {
                if (squad != null && squad.player == player) {
                    setBuilding(new Road(this));
                }
                player.spendResurces(ConstantManager.ROAD_COST);
            }
        }
    }
    public void buildBuilding(Building building, Player player){
        if ((relief==building.providedRelief || relief==building.secondProvidedRelief) && this.building==null){
            if (player.getResources()>= building.cost) {
                if (squad != null && squad.player == player && squad.speedLost>0) {
                    setBuilding(building);
                    Building.buildings.add(building);
                    player.spendResurces(building.cost);
                    squad.speedLost--;
                    if (building instanceof Trench){
                        updateNeighborTexture();
                        for (Hex h:getNearestHexes()) h.updateNeighborTexture();
                    }
                }
            }
        }
    }
    public void removeForest(Player player){
        if (relief==Relief.FOREST){
            if (squad != null && squad.player==player && squad.speedLost>0){
                setRelief(Relief.FIELD);
                player.addResurces(ConstantManager.REMOVE_FOREST_PRIZE);
                squad.speedLost--;
            }
        }
    }
    public void removeBuilding(Player player){
        if (building!=null && squad!=null && squad.player==player){
            if (!(building instanceof Road || building instanceof Trench)) player.addResurces(ConstantManager.REMOVE_BUILDING_PRIZE);
            building=null;
            squad.speedLost--;
        }
    }
    public void updateNeighborTexture(){
        if (building instanceof Trench){
            int i = 0;
            for (Hex h: getAllNearestHexes()){
                if (h != null) {
                    if (h.building instanceof Trench)
                        trenchTextureList.add(TextureManager.getInstance().trenchTextureMap.get(i * 60));
                }
                i++;
            }
        }
    }
    public Player getPrevailingPlayer(){
        Player maxRepPlayer=Game.getInstance().humanPlayer;
        for (Player p : Game.getInstance().players){
            if (reputation.get(p.fraction)>reputation.get(maxRepPlayer.fraction)){
                maxRepPlayer=p;
            }
        }
        return maxRepPlayer;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public Squad getSquad() {
        return squad;
    }

    public void setSquad(Squad squad) {
        this.squad = squad;
    }

    public Building getBuilding() {
        return building;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    public void setRelief(Relief relief) {
        this.relief = relief;
    }
    public void setCity(City city) {
        this.city = city;
    }

    public City getCity() {return city;}

    public HexBackground getBackground() {
        return background;
    }

    public void setBackground(HexBackground background) {
        this.background = background;
    }

    public int getReputation(Fraction fr){
        return reputation.get(fr).intValue();
    }
    public void addReputation(Fraction fr, double d){
        reputation.put(fr,reputation.getOrDefault(fr,0d)+d);
        if (reputation.get(fr)>5) reputation.put(fr,5d);
        if (reputation.get(fr)<0) reputation.put(fr,0d);
    }
    public double getDefence(Fraction fr){
        if (building instanceof Trench) return 1;
        if (building instanceof Fort && reputation.get(fr)>=ConstantManager.LOYALITY_REPUTATION_LIMIT) return (relief==Relief.MOUNTAIN?3:2);
        if (relief == Relief.MOUNTAIN) return 1;
        if (relief == Relief.FOREST) return 0.5;
        return 0;
    }
}

