/* Saving tracker: dates are integer days since 1970; saved[i] stores day + 1. */
static int saved[367], start, limit;
int leap(int y){return y%4==0 && (y%100!=0 || y%400==0);}
int duration(int y,int m,int d){return 365 + (leap(y) && (m<2 || (m==2 && d<=29)) || leap(y+1) && m>2 || leap(y+1) && m==2 && d>28);}
void init(int s,int l){start=s;limit=l;for(int i=1;i<=366;i++)saved[i]=0;}
void restore(int n,int day){if(n>=1&&n<=limit&&day>=start&&day<start+limit)saved[n]=day+1;}
int toggle(int n,int day){if(n<1||n>limit||day<start||day>=start+limit)return 0;if(saved[n]){saved[n]=0;return -1;}saved[n]=day+1;return 1;}
int entry(int n){return n>=1&&n<=limit?saved[n]:0;}
int goal(void){return limit*(limit+1)/2;}
int total(void){int s=0;for(int i=1;i<=limit;i++)if(saved[i])s+=i;return s;}
int count(void){int c=0;for(int i=1;i<=limit;i++)if(saved[i])c++;return c;}
int day_index(int t){int d=t-start+1;return d<0?0:d>limit?limit:d;}
int streak(int t,int best_mode){int run=0,best=0,day=day_index(t),week=(day+6)/7;for(int w=1;w<=week;w++){int target=w*7;if(target>limit)target=limit;int deadline=start+target-1,c=0;for(int i=1;i<=limit;i++)if(saved[i]&&saved[i]-1<=deadline)c++;if(c>=target){run++;if(run>best)best=run;}else if(t>deadline)run=0;}return best_mode?best:run;}
