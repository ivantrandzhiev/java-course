public class StockExchange {

    public static int findLocalMaxProfit (int[] prices, int start, int end)
    {
        int minValue = prices[start];
        int localMaxProfit = 0;

        for(int i = start+1; i <= end; i++)
        {
            if (prices[i] < minValue) {minValue = prices[i];}
            else
            {
                int profit = prices[i] - minValue;
                if (profit > localMaxProfit) {localMaxProfit = profit;}
            }

        }

        return localMaxProfit;

    }


    public static int maxProfit(int[] prices) {

        if (prices == null || prices.length < 2) {return 0;}

        int maxProfit = 0;
        for (int i =0; i < prices.length; i++)
        {
            int firstProfit = findLocalMaxProfit(prices, 0,i);
            int secondProfit = findLocalMaxProfit(prices, i, prices.length -1);

            int totalProfit = firstProfit + secondProfit;

            if (totalProfit > maxProfit) {
                maxProfit = totalProfit;
            }
        }

        return maxProfit;

    }

}