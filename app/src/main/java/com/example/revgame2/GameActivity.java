package com.example.revgame2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.revgame2.Entities.Buildings.Fort;
import com.example.revgame2.Entities.Buildings.Mine;
import com.example.revgame2.Entities.Buildings.PublishingOffice;
import com.example.revgame2.Entities.Buildings.Trench;
import com.example.revgame2.Entities.City;
import com.example.revgame2.Entities.Entity;
import com.example.revgame2.Entities.Buildings.Factory;
import com.example.revgame2.Entities.Buildings.Farm;
import com.example.revgame2.Entities.Buildings.Hangar;
import com.example.revgame2.Entities.Hex;
import com.example.revgame2.Entities.Buildings.Sawmill;
import com.example.revgame2.Entities.Soldier;
import com.example.revgame2.Entities.Squad;
import com.example.revgame2.databinding.ActivityGameBinding;

import java.util.Random;

public class GameActivity extends AppCompatActivity {
    public ActivityGameBinding binding;
    public Random random = new Random();
    private Game game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=ActivityGameBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intent = getIntent();

        int screenWidth = getIntent().getIntExtra("width",1);
        int screenHeight = getIntent().getIntExtra("height",1);

        game=Game.getInstance();
        game.setGameActivity(this);
        Game.getInstance().init(screenWidth,screenHeight,this);


        binding.nextStepButton.setOnClickListener(v -> {
            game.nextStep();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.menuBackground.setOnClickListener(v -> {
            setActivityState(ActivityState.Game);
        });
        binding.infoBackground.setOnClickListener(v -> {
            setActivityState(ActivityState.Game);
        });
        binding.menuButton.setOnClickListener(v -> {
            setActivityState(ActivityState.Menu);
        });
        binding.infoButton.setOnClickListener(v -> {
            setActivityState(ActivityState.Info);
        });
        binding.showReputationButton.setOnClickListener(v -> {
            game.showReputationFlag=!game.showReputationFlag;
            binding.reputationFractionView.setVisibility(game.showReputationFlag?View.VISIBLE:View.GONE);
            binding.gameView.invalidate();
        });
        binding.redRepButton.setOnClickListener(v -> {Game.getInstance().showReputationFraction=Fraction.RED;binding.gameView.invalidate();});
        binding.blueRepButton.setOnClickListener(v -> {Game.getInstance().showReputationFraction=Fraction.BLUE;binding.gameView.invalidate();});
        binding.blackRepButton.setOnClickListener(v -> {Game.getInstance().showReputationFraction=Fraction.BLACK;binding.gameView.invalidate();});
        binding.whiteRepButton.setOnClickListener(v -> {Game.getInstance().showReputationFraction=Fraction.WHITE;binding.gameView.invalidate();});
        binding.greenRepButton.setOnClickListener(v -> {Game.getInstance().showReputationFraction=Fraction.GREEN;binding.gameView.invalidate();});
        binding.yellowRepButton.setOnClickListener(v -> {Game.getInstance().showReputationFraction=Fraction.YELLOW;binding.gameView.invalidate();});
        binding.yellowRepButton.setOnClickListener(v -> {Game.getInstance().showReputationFraction=Fraction.YELLOW;binding.gameView.invalidate();});

        binding.spawnSoldierButton.setOnClickListener(v -> {
            if (Entity.selectedEntity != null && Entity.selectedEntity instanceof Hex){
                ((Hex) Entity.selectedEntity).spawnSquad(new Soldier((Hex) Entity.selectedEntity,game.humanPlayer));
            }
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildMountainRoadButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex) {
                ((Hex) Entity.selectedEntity).buildRoad(game.humanPlayer);
                Entity.unselect();
                game.updateUI();
                binding.gameView.invalidate();
            }
        });
        binding.buildSwampRoadButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex) {
                ((Hex) Entity.selectedEntity).buildRoad(game.humanPlayer);
                Entity.unselect();
                game.updateUI();
                binding.gameView.invalidate();
            }
        });
        binding.buildFarmButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new Farm((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.removeForestButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).removeForest(game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildFactoryButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new Factory((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildHangarButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new Hangar((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildSawmillButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new Sawmill((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildFortButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new Fort((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildPublishingOfficeButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new PublishingOffice((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildMountainFortButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new Fort((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.buildMineButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).buildBuilding(new Mine((Hex) Entity.selectedEntity),game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.removeBuildingButton.setOnClickListener(v -> removeBuilding());
        binding.removePublishingOfficeButton.setOnClickListener(v -> removeBuilding());
        binding.upgradeCityButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Hex)
                ((Hex) Entity.selectedEntity).getCity().tryUpgrade(game.humanPlayer);
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.fortifyButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Squad){
                ((Squad) Entity.selectedEntity).hex.buildBuilding(new Trench(((Squad) Entity.selectedEntity).hex),game.humanPlayer);
            }
            Entity.unselect();
            game.updateUI();
            binding.gameView.invalidate();
        });
        binding.hideButton.setOnClickListener(v -> {
            if (Entity.selectedEntity instanceof Squad){
                ((Squad) Entity.selectedEntity).tryHide();
            }
            Entity.unselect();
            binding.gameView.invalidate();
        });
        binding.selectRedButton.setOnClickListener(v -> selectFraction(Fraction.RED));
        binding.selectBlueButton.setOnClickListener(v -> selectFraction(Fraction.BLUE));
        binding.selectBlackButton.setOnClickListener(v -> selectFraction(Fraction.BLACK));
        binding.selectWhiteButton.setOnClickListener(v -> selectFraction(Fraction.WHITE));
        binding.selectGreenButton.setOnClickListener(v -> selectFraction(Fraction.GREEN));
        binding.selectYellowButton.setOnClickListener(v -> selectFraction(Fraction.YELLOW));
    }
    private void removeBuilding(){
        if (Entity.selectedEntity instanceof Hex)
            ((Hex) Entity.selectedEntity).removeBuilding(game.humanPlayer);
        Entity.unselect();
        game.updateUI();
        binding.gameView.invalidate();
    }
    private void selectFraction(Fraction fraction){
        if (Entity.selectedEntity instanceof Hex) {
            if (((Hex) Entity.selectedEntity).getBuilding() instanceof PublishingOffice) {
                ((PublishingOffice) ((Hex) Entity.selectedEntity).getBuilding()).setTargetFractionByPlayer(game.humanPlayer,fraction);
            }
        }
        Entity.unselect();
        game.updateUI();
        binding.gameView.invalidate();
    }
    private void setActivityState(ActivityState state){
        binding.menuBackground.setVisibility(View.GONE);
        binding.infoBackground.setVisibility(View.GONE);

        switch (state) {
            case Game:
                break;
            case Menu:
                binding.menuBackground.setVisibility(View.VISIBLE);
                break;
            case Info:
                binding.infoBackground.setVisibility(View.VISIBLE);
                break;
        }
    }


}
enum ActivityState {
    Game,Menu,Info
}