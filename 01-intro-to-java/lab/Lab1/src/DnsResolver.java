public class DnsResolver {

    public static int moveToNextHost(String[] from, String currentHost)
    {

        for(int i=0; i < from.length; i++)
        {
            if(from[i].equals(currentHost))
            {
                return i;
            }

        }
        return -1;
    }

    public static String resolve(String[] from, String[] to, String start){

        int destinationIndex = 0;
        boolean found = false;

        for (int i=0; i < from.length; i++)
        {
            if (from[i].equals(start))
            {
                destinationIndex=i;
                found = true;
                break;
            }

        }

        if (!found) {
            return start;
        }

        String fasterTravellerHost = to[destinationIndex];
        int fasterTravellerIndex = moveToNextHost(from, fasterTravellerHost);
        String slowerTravellerHost = to[destinationIndex];
        int slowerTravellerIndex = moveToNextHost(from, slowerTravellerHost);

        int counter = 0;

        while (fasterTravellerIndex != -1) {

            fasterTravellerHost = to[fasterTravellerIndex];
            fasterTravellerIndex = moveToNextHost(from, fasterTravellerHost);
            counter++;

            if (counter == 2) {

                slowerTravellerHost = to[slowerTravellerIndex];
                slowerTravellerIndex = moveToNextHost(from, slowerTravellerHost);
                counter = 0;

                if (fasterTravellerHost.equals(slowerTravellerHost)) {
                    return null;
                }
            }

        }


        return fasterTravellerHost;

    }
}
