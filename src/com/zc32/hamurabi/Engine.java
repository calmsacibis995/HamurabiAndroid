/*
 * HamurabiDroid - A modern Java rewrite of the original text-based game for Android.
 * Copyright (c) 2025 Stefanos Stefanidis. All rights reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

/*
 * File:
 * Engine.java
 *
 * Description:
 * Main game engine.
 *
 * Author:
 * zerocool32
 *
 * Created:
 * 2025.12.13
 */

package com.zc32.hamurabi;

import android.content.Context;

public class Engine {
	private final Context context;

    // Game phase enumeration.
	public enum Phase {
		YEAR_START,
		BUY_LAND,
		SELL_LAND,
		FEED_PEOPLE,
		PLANT_ACRES,
		YEAR_END,
        GAME_OVER
	}

	public Phase phase = Phase.YEAR_START;

	private byte year = 0;                          // Current year.
	private short harvest = 3000;                   // Last year's harvest in bushels.
	private short harvest_ratio = 3;                // Harvest ratio.
    private short population = 95;                  // City population.
    private short immigrants = 5;                   // New immigrants.
	private short storage = 2800;                   // Bushels currently in storage.
	private short eaten = 0;                        // Bushels eaten by rats.
	private short acres = 1000;                     // Owned acres of land.
	private byte land_price = 0;                    // Land price (ranges between 17-26 bushels/acre).
	private short bought_acres = 0;                 // Bought acres.
	private short sold_acres = 0;                   // Sold acres.
	private short fed_bushels = 0;                  // Number of fed bushels to the people.
    private short acres_planted = 0;                // Planted acres.
	private byte acres_per_person = 0;              // Acres/person.
	private double starved_average = 0;             // Percentage of people starved on average.
    private short starved = 0;                      // People who starved.
    private short total_deaths = 0;                 // Total number of deaths.

	public Engine(Context context) {
		this.context = context;
	}

    public Phase GetPhase() {
        return phase;
    }

    public byte GetYear() {
        return year;
    }

    /*
     * Step through this year.
     */
	public String GameStep() {
        short harvest_factor, people_fed, plague;
        StringBuilder sb = new StringBuilder();

        if (phase == Phase.GAME_OVER)
            return "";

        if (phase != Phase.YEAR_END)
            throw new IllegalStateException("Cannot step before year ends");

        harvest_factor = (short)(Math.random() * 5 + 1);
        harvest_ratio = harvest_factor;
        harvest = (short)(acres_planted * harvest_ratio);

        // 50% chance for the rats to eat half of the bushels harvested.
        if (harvest_ratio % 2 == 0)
            eaten = (short)(storage / harvest_factor);
        else
            eaten = 0;

        storage = (short)(storage - eaten + harvest);

        // Each person needs 20 bushels to survive.
        people_fed = (short)(fed_bushels / 20);
        if (people_fed >= population)
            starved = 0;
        else {
            starved = (short)Math.max(0, population - people_fed);
            population = people_fed;
            total_deaths += starved;
            starved_average = ((year - 1) * starved_average + (100.0 * starved / population)) / year;
            if (starved > (population * 45 / 100)) {    // If >45% of the population starved, then it's game over.
                sb.append(context.getString(R.string.starved_people_in_one_year, starved)).append("\n\n");
                sb.append("\n").append(FinalResults());
                phase = Phase.GAME_OVER;
                return sb.toString();
            }
        }

        // 15% chance for half of the population to die from plague.
        plague = (short)(Math.random() * 100);
        if (plague < 15) {
            sb.append(context.getString(R.string.horrible_plague_struck)).append("\n");
            population /= 2;
        }

        immigrants = (short)((Math.random() * 5 + 1) * (20 * acres + storage) / population / 100 + 1);

        return sb.toString();
	}

	private String YearStart() {
        StringBuilder sb = new StringBuilder();

        year++;

        if (year == 1) {
            eaten = (short)(harvest - storage);
            acres = (short)(harvest / harvest_ratio);
        }

        // New immigrants come to the city.
        population += immigrants;

        // Set land price for this year.
        SetLandPrice();

        // Year header
        sb.append(context.getString(R.string.year_text, year)).append("\n\n");
        sb.append(context.getString(R.string.previous_year_text)).append("\n");

        // Last year results
        sb.append(context.getString(R.string.people_starved, starved)).append("\n");
        sb.append(context.getString(R.string.new_immigrants,immigrants)).append("\n");
        sb.append(context.getString(R.string.city_population, population)).append("\n");
        sb.append(context.getString(R.string.city_acres, acres)).append("\n");

        sb.append(context.getString(R.string.harvest_per_acre, harvest_ratio)).append("\n");

        sb.append(context.getString(R.string.eaten_bushels, eaten)).append("\n");

        sb.append(context.getString(R.string.bushels_in_storage, storage)).append("\n\n");

        sb.append(context.getString(R.string.land_price, land_price)).append("\n");

        // Move to next phase
        phase = Phase.BUY_LAND;

        return sb.toString();
	}

	public String GetPrompt() {
		switch (phase) {
			case BUY_LAND:
                return context.getString(R.string.prompt_buy_land);
			case SELL_LAND:
                return context.getString(R.string.prompt_sell_land);
			case FEED_PEOPLE:
                return context.getString(R.string.prompt_feed_people);
			case PLANT_ACRES:
                return context.getString(R.string.prompt_plant_acres);
		}

        return "";
	}

    public String SubmitAnswer(int value) {
        StringBuilder sb = new StringBuilder();

        switch (phase) {
            case BUY_LAND:
                if (BuyLand(value)) phase = Phase.SELL_LAND;
                else sb.append(context.getString(R.string.think_again_bushels, storage)).append("\n");
                break;
            case SELL_LAND:
                if (SellLand(value)) phase = Phase.FEED_PEOPLE;
                else sb.append(context.getString(R.string.think_again_acres, acres)).append("\n");
                break;
            case FEED_PEOPLE:
                if (FeedPeople(value)) phase = Phase.PLANT_ACRES;
                else sb.append(context.getString(R.string.think_again_bushels, storage)).append("\n");
                break;
            case PLANT_ACRES:
                switch (PlantAcres(value)) {
                    case 0:
                        phase = Phase.YEAR_END;
                        sb.append(GameStep()); // Process deaths, plague, harvest
                        if (phase != Phase.GAME_OVER) {
                            // After the year ends, just move to BUY_LAND
                            phase = Phase.BUY_LAND;
                        }
                        break;
                    case 1:
                        sb.append(context.getString(R.string.think_again_acres, acres)).append("\n");
                        break;
                    case 2:
                        sb.append(context.getString(R.string.think_again_bushels, storage)).append("\n");
                        break;
                    case 3:
                        sb.append(context.getString(R.string.people_fields, population)).append("\n");
                        break;
                }
                break;
            case GAME_OVER:
                return FinalResults();
        }

        // If nothing has been added, show the next prompt
        if (sb.length() == 0)
            sb.append(GetPrompt());

        return sb.toString();
    }

	public void SetLandPrice() {
		land_price = (byte)((int)(Math.random() * 10) + 17);
	}

	public boolean BuyLand(int value) {
		if (value < 0)	// This should never happen.
			throw new IllegalStateException("Invalid number of acres");
		if (value == 0) {
			bought_acres = 0;
			return true;
		}

		bought_acres = (short)value;
		if (bought_acres * land_price <= storage) {
			acres += bought_acres;
			storage -= (short)(bought_acres * land_price);
			return true;
		} else
			return false;
	}

	public boolean SellLand(int value) {
		if (value < 0)
			throw new IllegalStateException("Invalid number of acres");
		if (value == 0) {
			sold_acres = 0;
			return true;
		}
        sold_acres = (short)value;
        if (sold_acres <= acres) {
			acres -= sold_acres;
			storage += (short)(sold_acres * land_price);
			return true;
		} else
			return false;
	}

    public boolean FeedPeople(int value) {
        if (value < 0)
            throw new IllegalStateException("Illegal number of bushels");

        fed_bushels = (short)value;
        if (fed_bushels <= storage) {
            storage -= fed_bushels;
            return true;
        } else
            return false;
    }

    public int PlantAcres(int value) {
        if (value < 0)
            throw new IllegalStateException("Illegal number of bushels");

        acres_planted = (short)value;
        if (acres_planted == 0)
            return 0;
        if (acres_planted > acres)
            return 1;
        if ((acres_planted / 2) > storage)
            return 2;
        if (acres_planted > population * 10)
            return 3;

        storage -= (short)(acres_planted / 2);
        return 0;
    }

    public String FinalResults() {
        if (population != 0)    // To avoid a division by zero.
            acres_per_person = (byte)(acres / population);

        StringBuilder sb = new StringBuilder();
        sb.append("Game Over!\n\n");

        sb.append("Years played: ").append(year).append("\n");
        sb.append("Population starved in total: ").append(total_deaths).append("\n");
        sb.append(String.format("Average starved per year: %.2f%%\n", starved_average));
        sb.append("Final population: ").append(population).append("\n");
        sb.append("Acres owned: ").append(acres).append("\n");
        sb.append("Acres per person: ").append(acres_per_person).append("\n");
        sb.append("Bushels in storage: ").append(storage).append("\n");

        return sb.toString();
    }
}
