'use client';
import {useEffect,useState} from 'react';
export default function Motion(){
 const [lite,setLite]=useState(false);
 useEffect(()=>{
 const root=document.documentElement,media=matchMedia('(prefers-reduced-motion: reduce)');
 root.dataset.lite=lite||media.matches?'true':'false';
 let raf=0;const nodes=[...document.querySelectorAll('.studio-heading h2,.studio-project,.studio-phase-grid article,.studio-about-layout h2,.studio-contact-inner h2')];
 const observer=new IntersectionObserver(entries=>entries.forEach(e=>{if(e.isIntersecting){e.target.classList.add('revealed');observer.unobserve(e.target)}}),{threshold:.04});
 if(!lite&&!media.matches)nodes.forEach((n,i)=>{n.classList.add('reveal');n.style.setProperty('--delay',Math.min(i%2,1)*55+'ms');observer.observe(n)});
 const bar=document.querySelector('.scroll-progress');
 function draw(){raf=0;const h=innerHeight;const progress=Math.max(0,Math.min(1,scrollY/Math.max(1,root.scrollHeight-h)));if(bar)bar.style.transform='scaleX('+progress+')';}
 const schedule=()=>{if(!raf)raf=requestAnimationFrame(draw)};
 window.addEventListener('scroll',schedule,{passive:true});window.addEventListener('resize',schedule);const onMedia=()=>{root.dataset.lite=lite||media.matches?'true':'false';if(media.matches)nodes.forEach(n=>n.classList.add('revealed'))};media.addEventListener('change',onMedia);draw();
 return()=>{cancelAnimationFrame(raf);observer.disconnect();nodes.forEach(n=>n.classList.remove('reveal','revealed'));window.removeEventListener('scroll',schedule);window.removeEventListener('resize',schedule);media.removeEventListener('change',onMedia)};
 },[lite]);
 return <><div className="scroll-progress" aria-hidden="true"/><button className="quality" aria-pressed={lite} onClick={()=>setLite(x=>!x)}>{lite?'Enable motion':'Reduce motion'}</button></>
}
